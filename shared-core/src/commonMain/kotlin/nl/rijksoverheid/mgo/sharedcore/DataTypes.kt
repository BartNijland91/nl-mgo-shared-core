@file:OptIn(ExperimentalJsExport::class, ExperimentalObjCName::class)

// FHIR 3.0 (STU3) data types, see https://hl7.org/fhir/STU3/datatypes.html
package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.Serializable
import kotlin.experimental.ExperimentalObjCName
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlin.native.ObjCName

@JsExport
@Serializable
data class CodeableConcept(
    val extension: List<Extension> = emptyList(),
    val coding: List<Coding> = emptyList(),
    val text: String? = null,
) {
    /** The text, or else the first available display name of the codings. */
    val name: String?
        get() = text ?: coding.firstNotNullOfOrNull { it.display }
}

@JsExport
@Serializable
data class Coding(
    val extension: List<Extension> = emptyList(),
    val system: String? = null,
    val version: String? = null,
    val code: String? = null,
    val display: String? = null,
    val userSelected: Boolean? = null,
)

@JsExport
@Serializable
data class Reference(
    val extension: List<Extension> = emptyList(),
    val reference: String? = null,
    val identifier: Identifier? = null,
    val display: String? = null,
)

@JsExport
@Serializable
data class Identifier(
    val extension: List<Extension> = emptyList(),
    val use: String? = null,
    val type: CodeableConcept? = null,
    val system: String? = null,
    val value: String? = null,
    val period: Period? = null,
    val assigner: Reference? = null,
)

/** Also used for FHIR `Age`, which has the same structure. */
@JsExport
@Serializable
data class Quantity(
    val extension: List<Extension> = emptyList(),
    val value: Double? = null,
    val comparator: String? = null,
    val unit: String? = null,
    val system: String? = null,
    val code: String? = null,
)

@JsExport
@Serializable
data class Period(
    val extension: List<Extension> = emptyList(),
    val start: String? = null,
    val end: String? = null,
)

/** Named `FhirRange` in Swift, where `Range` would hide the standard library type. */
@ObjCName("FhirRange")
@JsExport
@Serializable
data class Range(
    val extension: List<Extension> = emptyList(),
    val low: Quantity? = null,
    val high: Quantity? = null,
)

@JsExport
@Serializable
data class Annotation(
    val extension: List<Extension> = emptyList(),
    val authorReference: Reference? = null,
    val authorString: String? = null,
    val time: String? = null,
    val text: String? = null,
)

@JsExport
@Serializable
data class Narrative(
    val extension: List<Extension> = emptyList(),
    val status: String? = null,
    /** XHTML from the server: sanitize it before rendering it as HTML. */
    val div: String? = null,
)

@JsExport
@Serializable
data class Meta(
    val extension: List<Extension> = emptyList(),
    val versionId: String? = null,
    val lastUpdated: String? = null,
    val profile: List<String> = emptyList(),
    val security: List<Coding> = emptyList(),
    val tag: List<Coding> = emptyList(),
)

/** The extensions of a primitive value, which FHIR JSON puts in a sibling property prefixed with `_`. */
@JsExport
@Serializable
data class PrimitiveElement(
    val extension: List<Extension> = emptyList(),
)

/** An extension with either nested extensions or a value. Values of less common types are ignored. */
@JsExport
@Serializable
data class Extension(
    val url: String? = null,
    val extension: List<Extension> = emptyList(),
    val valueString: String? = null,
    val valueCode: String? = null,
    val valueUri: String? = null,
    val valueBoolean: Boolean? = null,
    val valueInteger: Int? = null,
    val valueDecimal: Double? = null,
    val valueDate: String? = null,
    val valueDateTime: String? = null,
    val valueCodeableConcept: CodeableConcept? = null,
    val valueCoding: Coding? = null,
    val valueQuantity: Quantity? = null,
    val valuePeriod: Period? = null,
    val valueRange: Range? = null,
    val valueReference: Reference? = null,
    val valueIdentifier: Identifier? = null,
)
