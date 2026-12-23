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
                  {"resource":{"resourceType":"Patient","id":"3"}},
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
    fun getConditionsReturnsEmptyListForEmptyBundle() = runTest {
        assertEquals(emptyList(), client(engine("""{"resourceType":"Bundle","total":0}""")).getConditions())
    }

    @Test
    fun getConditionsFailsOnHttpError() = runTest {
        assertFailsWith<ClientRequestException> {
            client(engine("{}", HttpStatusCode.Unauthorized)).getConditions()
        }
    }
}
