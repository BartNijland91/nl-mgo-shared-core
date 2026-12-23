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

    /** The text to show for this element, or `null` if it only has a label. */
    abstract val text: String?
}

@JsExport
@Serializable
@SerialName("SINGLE_VALUE")
data class SingleValue(
    override val id: String,
    override val label: String,
    val value: DisplayValue,
) : UiElement() {
    override val text: String? get() = value.display
}

@JsExport
@Serializable
@SerialName("MULTIPLE_VALUES")
data class MultipleValues(
    override val id: String,
    override val label: String,
    val value: List<DisplayValue>,
) : UiElement() {
    override val text: String get() = value.mapNotNull { it.display }.joinToString("\n")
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
    override val text: String? get() = null
}

internal fun singleValue(id: String, label: String, value: DisplayValue?): UiElement =
    if (value?.display == null) emptyValue(id, label) else SingleValue(id, label, value)

internal fun multipleValues(id: String, label: String, values: List<DisplayValue>?): UiElement =
    if (values.isNullOrEmpty()) emptyValue(id, label) else MultipleValues(id, label, values)

private fun emptyValue(id: String, label: String) = EmptyValue(id, label, display = "Niet ingevuld")

private const val SNOMED = "http://snomed.info/sct"

/** The web app also translates a few codes, none of which are used for the fields shown here. */
internal fun MgoCodeableConcept.toDisplayValue(): DisplayValue {
    if (!text.isNullOrEmpty()) return DisplayValue(text)
    val coding = preferredCoding()
    return DisplayValue(display = coding?.display ?: coding?.code, code = coding?.code, system = coding?.system)
}

private fun MgoCodeableConcept.preferredCoding(): MgoCoding? {
    val withDisplay = coding.filter { !it.display.isNullOrEmpty() }
    return coding.find { it.userSelected == true }
        ?: withDisplay.find { it.system == SNOMED }
        ?: withDisplay.firstOrNull()
        ?: coding.firstOrNull()
}
