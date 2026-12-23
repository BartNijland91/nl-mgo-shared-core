@file:OptIn(ExperimentalJsExport::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/**
 * FHIR 3.0 (STU3) [Condition](https://hl7.org/fhir/STU3/condition.html).
 *
 * Dates are strings, because FHIR allows partial dates such as `2001`. Choice elements such as `onset[x]`
 * have one property per type, as in the JSON; at most one of them is set.
 * Not included: `contained` resources and the `id` of nested elements.
 */
@JsExport
@Serializable
data class Condition(
    val resourceType: String,
    val id: String? = null,
    val meta: Meta? = null,
    val implicitRules: String? = null,
    val language: String? = null,
    val text: Narrative? = null,
    val extension: List<Extension> = emptyList(),
    val modifierExtension: List<Extension> = emptyList(),
    val identifier: List<Identifier> = emptyList(),
    val clinicalStatus: String? = null,
    /** Extensions of [clinicalStatus]. */
    @SerialName("_clinicalStatus") val clinicalStatusElement: PrimitiveElement? = null,
    val verificationStatus: String? = null,
    /** Extensions of [verificationStatus]. */
    @SerialName("_verificationStatus") val verificationStatusElement: PrimitiveElement? = null,
    val category: List<CodeableConcept> = emptyList(),
    val severity: CodeableConcept? = null,
    val code: CodeableConcept? = null,
    val bodySite: List<CodeableConcept> = emptyList(),
    val subject: Reference? = null,
    val context: Reference? = null,
    val onsetDateTime: String? = null,
    val onsetAge: Quantity? = null,
    val onsetPeriod: Period? = null,
    val onsetRange: Range? = null,
    val onsetString: String? = null,
    val abatementDateTime: String? = null,
    val abatementAge: Quantity? = null,
    val abatementBoolean: Boolean? = null,
    val abatementPeriod: Period? = null,
    val abatementRange: Range? = null,
    val abatementString: String? = null,
    val assertedDate: String? = null,
    val asserter: Reference? = null,
    val stage: ConditionStage? = null,
    val evidence: List<ConditionEvidence> = emptyList(),
    val note: List<Annotation> = emptyList(),
) {
    val name: String?
        get() = code?.name
}

@JsExport
@Serializable
data class ConditionStage(
    val extension: List<Extension> = emptyList(),
    val modifierExtension: List<Extension> = emptyList(),
    val summary: CodeableConcept? = null,
    val assessment: List<Reference> = emptyList(),
)

@JsExport
@Serializable
data class ConditionEvidence(
    val extension: List<Extension> = emptyList(),
    val modifierExtension: List<Extension> = emptyList(),
    val code: List<CodeableConcept> = emptyList(),
    val detail: List<Reference> = emptyList(),
)
