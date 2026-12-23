package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlin.test.Test
import kotlin.test.assertEquals

class ZibProblemDetailsTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val problems = zibProblemFixtures.map { (fhir, _) -> parseZibProblem(json.decodeFromString(fhir)) }

    @Test
    fun detailsMatchTheWebApp() {
        assertEquals(problems.size, zibProblemDetailsFixtures.size)
        problems.zip(zibProblemDetailsFixtures).forEach { (problem, expected) ->
            assertEquals(json.parseToJsonElement(expected), json.encodeToJsonElement(zibProblemDetails(problem)))
        }
    }

    @Test
    fun bodySitesWithoutLateralityAreOneField() {
        val bodySites = listOf("Wrist", "Heart").map { ZibProblemBodySite(it, emptyList(), emptyList()) }
        val group = zibProblemDetails(problems.first().copy(bodySite = bodySites)).children.single()

        assertEquals("Wrist\nHeart", group.fields.single { it.label == "Locatie in het lichaam" }.text)
    }

    @Test
    fun missingValuesHaveAText() {
        assertEquals("Niet ingevuld", SingleValue("id", "label", DisplayValue("")).text)
        assertEquals("Niet ingevuld", MultipleValues("id", "label", listOf(DisplayValue())).text)
        assertEquals("Niet ingevuld", referenceValue("id", "label", MgoReference()).text)
        assertEquals("Patient/1", referenceValue("id", "label", MgoReference("Patient/1")).text)
    }
}
