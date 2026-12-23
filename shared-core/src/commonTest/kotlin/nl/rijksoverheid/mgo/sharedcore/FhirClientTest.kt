package nl.rijksoverheid.mgo.sharedcore

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

class FhirClientTest {
    private fun engine(json: String, status: HttpStatusCode = HttpStatusCode.OK) = MockEngine {
        respond(json, status, headersOf(HttpHeaders.ContentType, "application/fhir+json"))
    }

    private fun client(engine: MockEngine) = FhirClient(engine, "Bearer token", "target")

    @Test
    fun getConditionsSendsTheRequiredRequest() = runTest {
        val engine = engine("""{"resourceType":"Bundle"}""")
        val client = client(engine)

        client.getConditions()
        client.getConditions()

        val request = engine.requestHistory.first()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("https://dvp-proxy.test.mgo.irealisatie.nl/fhir/Condition", request.url.toString())
        assertEquals("mocky.hospital", request.headers["X-MGO-HEALTHCARE-MEDMIJ-ID"])
        assertEquals("48", request.headers["X-MGO-DATASERVICE-ID"])
        assertEquals("target", request.headers["X-MGO-DVA-TARGET"])
        assertEquals("Bearer token", request.headers[HttpHeaders.Authorization])
        assertEquals(
            listOf("application/fhir+json; fhirVersion=3.0"),
            request.headers.getAll(HttpHeaders.Accept),
        )
        val correlationIds = engine.requestHistory.map { assertNotNull(it.headers["X-Correlation-ID"]) }
        assertNotEquals(correlationIds[0], correlationIds[1])
    }

    @Test
    fun getConditionsParsesOnlyConditions() = runTest {
        val conditions = client(
            engine(
                """
                {"resourceType":"Bundle","entry":[
                  {"resource":{"resourceType":"Condition","id":"1","onsetDateTime":"2024-01-02",
                    "code":{"text":"Headache","coding":[{"display":"Cephalalgia"}]}}},
                  {"resource":{"resourceType":"Condition","id":"2",
                    "code":{"coding":[{"code":"1"},{"system":"s","code":"2","display":"Asthma"}]}}},
                  {"resource":{"resourceType":"AllergyIntolerance","id":"3","category":["food"]}},
                  {"fullUrl":"urn:4"}
                ]}
                """,
            ),
        ).getConditions()

        assertEquals(listOf<String?>("1", "2"), conditions.map { it.id })
        assertEquals(listOf<String?>("Headache", "Asthma"), conditions.map { it.name })
        assertEquals("2024-01-02", conditions.first().onsetDateTime)
    }

    @Test
    fun getConditionsParsesAllFields() = runTest {
        val condition = client(
            engine(
                """
                {"entry":[{"resource":{
                  "resourceType":"Condition","id":"1","language":"nl","implicitRules":"rules",
                  "meta":{"versionId":"1","lastUpdated":"2023-06-22T05:04:29.976+00:00","profile":["zib-Problem"]},
                  "text":{"status":"generated","div":"<div>text</div>"},
                  "extension":[{"url":"a","extension":[{"url":"b","valueBoolean":true}]}],
                  "modifierExtension":[{"url":"c","valueInteger":3}],
                  "identifier":[{"use":"official","system":"s","value":"v","period":{"start":"2001"}}],
                  "clinicalStatus":"inactive",
                  "_clinicalStatus":{"extension":[{"url":"spec","valueCodeableConcept":{"text":"Inactief"}}]},
                  "verificationStatus":"unknown",
                  "_verificationStatus":{"extension":[{"url":"spec","valueCodeableConcept":{"text":"Unknown"}}]},
                  "category":[{"text":"diagnosis"}],
                  "severity":{"text":"severe"},
                  "code":{"coding":[{"system":"s","version":"1","code":"c","display":"Fracture","userSelected":true}]},
                  "bodySite":[{"extension":[{"url":"side","valueCodeableConcept":{"text":"Right"}}],"text":"Wrist"}],
                  "subject":{"reference":"Patient/1","display":"Patient"},
                  "context":{"reference":"Encounter/1"},
                  "onsetAge":{"value":42.5,"unit":"a"},
                  "abatementRange":{"low":{"value":43},"high":{"value":44}},
                  "assertedDate":"2001-02",
                  "asserter":{"identifier":{"value":"practitioner"}},
                  "stage":{"summary":{"text":"stage 1"},"assessment":[{"reference":"Observation/1"}]},
                  "evidence":[{"code":[{"text":"pain"}],"detail":[{"reference":"Observation/2"}]}],
                  "note":[{"authorString":"Doctor","time":"2001","text":"Fell on ice"}]
                }}]}
                """,
            ),
        ).getConditions().single()

        val expected = Condition(
            resourceType = "Condition",
            id = "1",
            language = "nl",
            implicitRules = "rules",
            meta = Meta(versionId = "1", lastUpdated = "2023-06-22T05:04:29.976+00:00", profile = listOf("zib-Problem")),
            text = Narrative(status = "generated", div = "<div>text</div>"),
            extension = listOf(Extension(url = "a", extension = listOf(Extension(url = "b", valueBoolean = true)))),
            modifierExtension = listOf(Extension(url = "c", valueInteger = 3)),
            identifier = listOf(Identifier(use = "official", system = "s", value = "v", period = Period(start = "2001"))),
            clinicalStatus = "inactive",
            clinicalStatusElement = specification("Inactief"),
            verificationStatus = "unknown",
            verificationStatusElement = specification("Unknown"),
            category = listOf(CodeableConcept(text = "diagnosis")),
            severity = CodeableConcept(text = "severe"),
            code = CodeableConcept(
                coding = listOf(Coding(system = "s", version = "1", code = "c", display = "Fracture", userSelected = true)),
            ),
            bodySite = listOf(
                CodeableConcept(
                    extension = listOf(Extension(url = "side", valueCodeableConcept = CodeableConcept(text = "Right"))),
                    text = "Wrist",
                ),
            ),
            subject = Reference(reference = "Patient/1", display = "Patient"),
            context = Reference(reference = "Encounter/1"),
            onsetAge = Quantity(value = 42.5, unit = "a"),
            abatementRange = Range(low = Quantity(value = 43.0), high = Quantity(value = 44.0)),
            assertedDate = "2001-02",
            asserter = Reference(identifier = Identifier(value = "practitioner")),
            stage = ConditionStage(
                summary = CodeableConcept(text = "stage 1"),
                assessment = listOf(Reference(reference = "Observation/1")),
            ),
            evidence = listOf(
                ConditionEvidence(
                    code = listOf(CodeableConcept(text = "pain")),
                    detail = listOf(Reference(reference = "Observation/2")),
                ),
            ),
            note = listOf(Annotation(authorString = "Doctor", time = "2001", text = "Fell on ice")),
        )
        assertEquals(expected, condition)
        assertEquals("Fracture", condition.name)
    }

    private fun specification(text: String) = PrimitiveElement(
        listOf(Extension(url = "spec", valueCodeableConcept = CodeableConcept(text = text))),
    )

    @Test
    fun getConditionsResponseContainsTheFullJson() = runTest {
        val body = """
            {
              "entry": [
                {
                  "resource": {
                    "resourceType": "Condition",
                    "id": "1",
                    "unknown": 1.50
                  }
                },
                {
                  "other": [
                    null,
                    "a \"quote\"",
                    {}
                  ]
                }
              ]
            }
        """.trimIndent()

        val response = client(engine(body.replace("\n", ""))).getConditionsResponse()

        assertEquals(body, response.json)
        assertEquals(listOf(Condition(resourceType = "Condition", id = "1")), response.conditions)
    }

    @Test
    fun getConditionsReturnsEmptyListForEmptyBundle() = runTest {
        assertEquals(emptyList(), client(engine("""{"resourceType":"Bundle","total":0}""")).getConditions())
    }

    @Test
    fun getConditionsFailsOnHttpError() = runTest {
        assertFailsWith<ClientRequestException> {
            client(engine("{}", HttpStatusCode.Unauthorized)).getConditions()
        }
    }

    @Test
    fun getMedicalRecordsReturnsWhatTheAppsShow() = runTest {
        val bundle = """{"resourceType":"Bundle","entry":[{"resource":${zibProblemFixtures.first().first}}]}"""
        val result = client(engine(bundle)).getMedicalRecords()
        val record = result.records.single()

        assertEquals(null, result.message)
        assertEquals(HcimCardDetails("Fracture of wrist (disorder)", "Mocky hospital"), record.card)
        assertEquals(record.card.title, record.summary.label)
        assertEquals(listOf("Bekijk alle gegevens"), record.summary.children.flatMap { it.links }.map { it.label })
        assertEquals("Medische klacht", record.details.label)
    }

    @Test
    fun getMedicalRecordsReturnsAMessageWithoutRecords() = runTest {
        assertEquals(
            HealthRecordsResult(emptyList(), "Geen gegevens gevonden"),
            client(engine("""{"resourceType":"Bundle"}""")).getMedicalRecords(),
        )

        val failed = client(engine("{}", HttpStatusCode.Unauthorized)).getMedicalRecords()
        assertEquals(true, failed.isError)
        assertEquals(true, failed.message?.startsWith("Ophalen mislukt: "))
    }
}
