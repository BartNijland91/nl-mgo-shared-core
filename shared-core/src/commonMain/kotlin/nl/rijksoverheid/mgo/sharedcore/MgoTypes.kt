@file:OptIn(ExperimentalJsExport::class)

// The value types used in zibs, with the same JSON as the `mgo-hcim-parse` package of the MGO web app.
package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@JsExport
@Serializable
data class MgoCodeableConcept(
    val text: String? = null,
    val coding: List<MgoCoding>,
    /** `true` when the value comes from a FHIR extension. */
    @SerialName("_ext") val isExtension: Boolean = false,
) {
    @Required
    @SerialName("_type")
    val valueType: String = "codeableConcept"
}

@JsExport
@Serializable
data class MgoCoding(
    val code: String? = null,
    val display: String? = null,
    val system: String? = null,
    val userSelected: Boolean? = null,
)

@JsExport
@Serializable
data class MgoIdentifier(
    val use: String? = null,
    val system: String? = null,
    val value: String? = null,
    val type: MgoIdentifierType? = null,
) {
    @Required
    @SerialName("_type")
    val valueType: String = "identifier"
}

@JsExport
@Serializable
data class MgoIdentifierType(
    val text: String? = null,
    val coding: List<MgoCoding>,
)

@JsExport
@Serializable
data class MgoReference(
    val reference: String? = null,
    val display: String? = null,
) {
    @Required
    @SerialName("_type")
    val valueType: String = "reference"
}

/** A possibly partial date, such as `2001`. */
@JsExport
@Serializable
data class MgoDateTime(val value: String) {
    @Required
    @SerialName("_type")
    val valueType: String = "dateTime"
}

@JsExport
@Serializable
data class MgoAnnotation(
    val time: String? = null,
    val text: String? = null,
    val author: MgoReference? = null,
) {
    @Required
    @SerialName("_type")
    val valueType: String = "annotation"
}

internal fun CodeableConcept.toMgo(isExtension: Boolean = false) =
    MgoCodeableConcept(text, coding.map { it.toMgo() }, isExtension)

internal fun Coding.toMgo() = MgoCoding(code, display, system, userSelected)

internal fun Identifier.toMgo() =
    MgoIdentifier(use, system, value, type?.let { type -> MgoIdentifierType(type.text, type.coding.map { it.toMgo() }) })

internal fun Reference.toMgo() = MgoReference(reference, display)

internal fun Annotation.toMgo() = MgoAnnotation(time, text, authorReference?.toMgo())

/** The codeable concept of the first extension with this URL. */
internal fun List<Extension>.codeableConcept(url: String): MgoCodeableConcept? =
    firstOrNull { it.url == url }?.valueCodeableConcept?.toMgo(isExtension = true)

/** The codeable concepts of all extensions with this URL. */
internal fun List<Extension>.codeableConcepts(url: String): List<MgoCodeableConcept> =
    filter { it.url == url }.mapNotNull { it.valueCodeableConcept?.toMgo(isExtension = true) }

/** Maps a list, or returns `null` when it is empty: zibs leave out empty lists. */
internal fun <T, R> List<T>.mapOrNull(transform: (T) -> R): List<R>? = map(transform).ifEmpty { null }
