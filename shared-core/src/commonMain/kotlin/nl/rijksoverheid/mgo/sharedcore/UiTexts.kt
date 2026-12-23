@file:OptIn(ExperimentalJsExport::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/** The fixed texts of the apps. */
@JsExport
data class UiTexts(
    val homeTitle: String,
    val detailsTitle: String,
    val back: String,
    val loading: String,
)

/** Returns the Dutch texts. */
@JsExport
fun getUiTexts() = UiTexts(
    homeTitle = "Dossier",
    detailsTitle = "Alle gegevens",
    back = "Terug",
    loading = "Laden…",
)
