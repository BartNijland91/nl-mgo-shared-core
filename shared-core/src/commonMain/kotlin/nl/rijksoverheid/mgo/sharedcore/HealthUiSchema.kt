@file:OptIn(ExperimentalJsExport::class)

// Describes what a screen shows, with the same JSON as the `mgo-hcim-ui` package of the MGO web app.
package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@JsExport
@Serializable
data class HealthUiSchema(
    val id: String? = null,
    val label: String,
    val children: List<HealthUiGroup>,
)

@JsExport
@Serializable
data class HealthUiGroup(
    val id: String? = null,
    val label: String? = null,
    val excludeFromPrint: Boolean = false,
    val children: List<UiElement>,
) {
    @Required
    val type: String = "HEALTH_UI_GROUP"

    /** The [children] that show a value. */
    val fields: List<UiElement> get() = children.filter { it !is ReferenceLink }

    /** The [children] that open all fields of the resource. */
    val links: List<UiElement> get() = children.filter { it is ReferenceLink }
}

@JsExport
@Serializable
data class DisplayValue(
    val display: String? = null,
    val code: String? = null,
    val system: String? = null,
)

@JsExport
@Serializable
sealed class UiElement {
    abstract val id: String
    abstract val label: String

    /** The text to show for this element. */
    abstract val text: String
}

@JsExport
@Serializable
@SerialName("SINGLE_VALUE")
data class SingleValue(
    override val id: String,
    override val label: String,
    val value: DisplayValue,
) : UiElement() {
    override val text: String get() = value.display.orEmpty().ifEmpty { NO_VALUE }
}

@JsExport
@Serializable
@SerialName("MULTIPLE_VALUES")
data class MultipleValues(
    override val id: String,
    override val label: String,
    val value: List<DisplayValue>,
) : UiElement() {
    override val text: String get() = value.mapNotNull { it.display }.joinToString("\n").ifEmpty { NO_VALUE }
}

@JsExport
@Serializable
@SerialName("EMPTY_VALUE")
data class EmptyValue(
    override val id: String,
    override val label: String,
    val display: String,
) : UiElement() {
    override val text: String get() = display
}

/** A link to all fields of the resource with this [reference]. */
@JsExport
@Serializable
@SerialName("REFERENCE_LINK")
data class ReferenceLink(
    override val id: String,
    override val label: String,
    val reference: String,
) : UiElement() {
    override val text: String get() = label
}

@JsExport
@Serializable
@SerialName("REFERENCE_VALUE")
data class ReferenceValue(
    override val id: String,
    override val label: String,
    val display: String? = null,
    val reference: String? = null,
) : UiElement() {
    override val text: String get() = (display ?: reference).orEmpty().ifEmpty { NO_VALUE }
}

private const val NO_VALUE = "Niet ingevuld"

internal fun singleValue(id: String, label: String, value: DisplayValue?): UiElement =
    if (value?.display == null) emptyValue(id, label) else SingleValue(id, label, value)

internal fun multipleValues(id: String, label: String, values: List<DisplayValue>?): UiElement =
    if (values.isNullOrEmpty()) emptyValue(id, label) else MultipleValues(id, label, values)

internal fun referenceValue(id: String, label: String, value: MgoReference?): UiElement =
    if (value?.display == null && value?.reference == null) {
        emptyValue(id, label)
    } else {
        ReferenceValue(id, label, value.display, value.reference)
    }

private fun emptyValue(id: String, label: String) = EmptyValue(id, label, display = NO_VALUE)

private const val SNOMED = "http://snomed.info/sct"

/**
 * Set [withSystem] to add the code and its system to the text, as in the details of the web app.
 * The web app also translates a few codes, none of which are used for the fields shown here.
 */
internal fun MgoCodeableConcept.toDisplayValue(withSystem: Boolean = false): DisplayValue {
    if (!text.isNullOrEmpty()) return DisplayValue(text)
    val coding = preferredCoding()
    val display = if (withSystem) coding?.displayWithSystem() else coding?.display ?: coding?.code
    return DisplayValue(display, code = coding?.code, system = coding?.system)
}

private fun MgoCoding.displayWithSystem(): String? {
    val codeInSystem = if (code != null && system != null) "$code in codesysteem $system" else system ?: code
    return listOfNotNull(display, codeInSystem?.let { "($it)" }).joinToString(" ").ifEmpty { null }
}

private fun MgoCodeableConcept.preferredCoding(): MgoCoding? {
    val withDisplay = coding.filter { !it.display.isNullOrEmpty() }
    return coding.find { it.userSelected == true }
        ?: withDisplay.find { it.system == SNOMED }
        ?: withDisplay.firstOrNull()
        ?: coding.firstOrNull()
}
