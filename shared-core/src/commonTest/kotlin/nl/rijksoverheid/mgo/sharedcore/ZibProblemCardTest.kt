package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class ZibProblemCardTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val snomed = MgoCoding(code = "1", display = "Snomed", system = "http://snomed.info/sct")
    private val other = MgoCoding(code = "2", display = "Other", system = "http://example.com")

    @Test
    fun cardMatchesTheWebApp() {
        val problem = parseZibProblem(json.decodeFromString(zibProblemFixtures.first().first))

        assertEquals(HcimCardDetails("Fracture of wrist (disorder)", null), zibProblemCard(problem, null))
        assertEquals("Mocky hospital", zibProblemCard(problem, "Mocky hospital").description)
    }

    @Test
    fun titleUsesTheTextOrThePreferredCoding() {
        assertEquals("Text", title(snomed, text = "Text"))
        assertEquals("Snomed", title(other, snomed))
        assertEquals("Other", title(snomed, other.copy(userSelected = true)))
        assertEquals("Other", title(snomed.copy(display = null), other))
        assertEquals("1", title(snomed.copy(display = null)))
        assertEquals("Medische klacht", title())
        assertEquals("Medische klacht", zibProblemCard(problem(null), null).title)
    }

    private fun title(vararg coding: MgoCoding, text: String? = null) =
        zibProblemCard(problem(MgoCodeableConcept(text, coding.toList())), null).title

    private fun problem(code: MgoCodeableConcept?) = ZibProblem(
        referenceId = "Condition/1",
        resourceType = "Condition",
        profile = "profile",
        fhirVersion = "R3",
        clinicalStatus = ZibProblemClinicalStatus(),
        verificationStatus = ZibProblemVerificationStatus(),
        code = code,
    )
}
