package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ZibProblemTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parseZibProblemMatchesTheWebApp() {
        zibProblemFixtures.forEach { (fhir, zib) ->
            val problem = parseZibProblem(json.decodeFromString(fhir))

            assertEquals(json.parseToJsonElement(zib).withoutNulls(), json.encodeToJsonElement(problem))
        }
    }

    @Test
    fun parseZibProblemFailsWithoutTheProfile() {
        assertFailsWith<IllegalArgumentException> { parseZibProblem(Condition(resourceType = "Condition", id = "1")) }
    }

    /** The snapshots of the web app show undefined properties as null. */
    private fun JsonElement.withoutNulls(): JsonElement = when (this) {
        is JsonObject -> JsonObject(filterValues { it != JsonNull }.mapValues { it.value.withoutNulls() })
        is JsonArray -> JsonArray(map { it.withoutNulls() })
        else -> this
    }
}
