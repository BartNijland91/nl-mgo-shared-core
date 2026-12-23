@file:OptIn(ExperimentalJsExport::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@JsExport
@Serializable
data class HealthCategoryGroup(
    val id: String,
    val heading: String,
    val categories: List<HealthCategory>,
)

@JsExport
@Serializable
data class HealthCategory(
    val id: String,
    val heading: String,
    @SerialName("short_description") val shortDescription: String,
    /** Whether [FhirClient.getMedicalRecords] returns the records of this category. */
    val hasRecords: Boolean = false,
)

private val json = Json { ignoreUnknownKeys = true }

/** Returns the health categories of the MGO app by group, with Dutch texts. */
@JsExport
fun getHealthCategoryGroups(): List<HealthCategoryGroup> =
    json.decodeFromString<List<HealthCategoryGroup>>(HEALTH_CATEGORIES_JSON).map { group ->
        group.copy(
            heading = healthCategoriesCopy.getValue(group.heading),
            categories = group.categories.map {
                it.copy(
                    heading = healthCategoriesCopy.getValue(it.heading),
                    shortDescription = healthCategoriesCopy.getValue(it.shortDescription),
                    hasRecords = it.id == "problems",
                )
            },
        )
    }
