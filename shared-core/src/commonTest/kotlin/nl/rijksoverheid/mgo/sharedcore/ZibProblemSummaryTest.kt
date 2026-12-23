package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ZibProblemSummaryTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val problems = zibProblemFixtures.map { (fhir, _) -> parseZibProblem(json.decodeFromString(fhir)) }

    @Test
    fun summaryMatchesTheWebApp() {
        assertEquals(problems.size, zibProblemSummaryFixtures.size)
        problems.zip(zibProblemSummaryFixtures).forEach { (problem, expected) ->
            assertEquals(json.parseToJsonElement(expected), json.encodeToJsonElement(zibProblemSummary(problem, null)))
        }
    }

    @Test
    fun summaryShowsTheOrganizationAndHidesAMissingNote() {
        val elements = zibProblemSummary(problems.first().copy(note = null), "Mocky hospital").children
            .flatMap { it.children }

        assertEquals("Mocky hospital", elements.single { it.label == "Zorgaanbieder" }.text)
        assertTrue(elements.none { it.label == "Extra uitleg" })
    }
}
