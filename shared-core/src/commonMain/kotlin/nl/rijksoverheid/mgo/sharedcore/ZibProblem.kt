@file:OptIn(ExperimentalJsExport::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

private const val PROFILE = "http://nictiz.nl/fhir/StructureDefinition/zib-Problem"
private const val CODE_SPECIFICATION = "http://nictiz.nl/fhir/StructureDefinition/code-specification"
private const val BODY_SITE_QUALIFIER = "http://nictiz.nl/fhir/StructureDefinition/BodySite-Qualifier"

/**
 * The zib (HCIM) [Problem v4.1 (2017)](https://zibs.nl/wiki/Problem-v4.1(2017EN)), as defined by the
 * [zib-Problem profile](https://simplifier.net/packages/nictiz.fhir.nl.stu3.zib2017/2.2.18/files/2317327).
 *
 * The JSON is the same as that of `zibProblem` in the MGO web app. The comments name the zib concepts.
 */
@JsExport
@Serializable
data class ZibProblem(
    val id: String? = null,
    val referenceId: String,
    val resourceType: String,
    val profile: String,
    val fhirVersion: String,
    /** BasicElements: IdentificationNumber (NL-CM:0.0.6). */
    val identifier: List<MgoIdentifier>? = null,
    /** BasicElements: Subject (NL-CM:0.0.11). */
    val subject: MgoReference? = null,
    /** ProblemStartDate (NL-CM:5.1.6). */
    val onsetDateTime: MgoDateTime? = null,
    /** BasicElements: Author (NL-CM:0.0.2). */
    val asserter: MgoReference? = null,
    /** ProblemStatus (NL-CM:5.1.4). */
    val clinicalStatus: ZibProblemClinicalStatus,
    /** VerificationStatus (NL-CM:5.1.10). */
    val verificationStatus: ZibProblemVerificationStatus,
    /** ProblemType (NL-CM:5.1.8). */
    val category: List<MgoCodeableConcept>? = null,
    /** ProblemName (NL-CM:5.1.3). */
    val code: MgoCodeableConcept? = null,
    /** ProblemAnatomicalLocation (NL-CM:5.1.11). */
    val bodySite: List<ZibProblemBodySite>? = null,
    /** ProblemEndDate (NL-CM:5.1.9). */
    val abatementDateTime: MgoDateTime? = null,
    /** Comment (NL-CM:5.1.5). */
    val note: List<MgoAnnotation>? = null,
)

@JsExport
@Serializable
data class ZibProblemClinicalStatus(val problemStatusCodelist: MgoCodeableConcept? = null)

@JsExport
@Serializable
data class ZibProblemVerificationStatus(val verificatieStatusCodelijst: MgoCodeableConcept? = null)

@JsExport
@Serializable
data class ZibProblemBodySite(
    val text: String? = null,
    val coding: List<MgoCoding>,
    /** ProblemLaterality (NL-CM:5.1.12). */
    val laterality: List<MgoCodeableConcept>,
) {
    @Required
    @SerialName("_type")
    val valueType: String = "codeableConcept"
}

/** Converts a FHIR 3.0 condition to the zib Problem. Throws when it does not have the zib-Problem profile. */
@JsExport
@Throws(IllegalArgumentException::class)
fun parseZibProblem(resource: Condition): ZibProblem {
    val profiles = resource.meta?.profile.orEmpty()
    require(PROFILE in profiles) { "Resource does not have the expected profile: \"$PROFILE\". Got: $profiles" }

    return ZibProblem(
        id = resource.id,
        referenceId = "${resource.resourceType}/${resource.id}",
        resourceType = resource.resourceType,
        profile = PROFILE,
        fhirVersion = "R3",
        identifier = resource.identifier.mapOrNull { it.toMgo() },
        subject = resource.subject?.toMgo(),
        onsetDateTime = resource.onsetDateTime?.let(::MgoDateTime),
        asserter = resource.asserter?.toMgo(),
        clinicalStatus = ZibProblemClinicalStatus(
            resource.clinicalStatusElement?.extension?.codeableConcept(CODE_SPECIFICATION),
        ),
        verificationStatus = ZibProblemVerificationStatus(
            resource.verificationStatusElement?.extension?.codeableConcept(CODE_SPECIFICATION),
        ),
        category = resource.category.mapOrNull { it.toMgo() },
        code = resource.code?.toMgo(),
        bodySite = resource.bodySite.mapOrNull { bodySite ->
            ZibProblemBodySite(
                text = bodySite.text,
                coding = bodySite.coding.map { it.toMgo() },
                laterality = bodySite.extension.codeableConcepts(BODY_SITE_QUALIFIER),
            )
        },
        abatementDateTime = resource.abatementDateTime?.let(::MgoDateTime),
        note = resource.note.mapOrNull { it.toMgo() },
    )
}
