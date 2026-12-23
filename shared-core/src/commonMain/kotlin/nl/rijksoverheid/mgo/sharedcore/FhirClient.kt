package nl.rijksoverheid.mgo.sharedcore

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private const val FHIR_BASE_URL = "https://dvp-proxy.test.mgo.irealisatie.nl/fhir"

class FhirClient internal constructor(
    engine: HttpClientEngine,
    private val authorization: String,
    private val dvaTarget: String,
) {
    constructor(authorization: String, dvaTarget: String) :
        this(platformHttpEngine(), authorization, dvaTarget)

    private val json = Json { ignoreUnknownKeys = true }

    private val httpClient = HttpClient(engine) {
        expectSuccess = true
    }

    /** Fetches the medical complaints. Throws on a network failure, HTTP error status or invalid JSON. */
    @OptIn(ExperimentalUuidApi::class)
    @Throws(Exception::class)
    suspend fun getConditions(): List<Condition> {
        val response = httpClient.get("$FHIR_BASE_URL/Condition") {
            header("X-MGO-HEALTHCARE-MEDMIJ-ID", "mocky.hospital")
            header("X-MGO-DATASERVICE-ID", "48")
            header("X-MGO-DVA-TARGET", dvaTarget)
            header("X-Correlation-ID", Uuid.random().toString())
            header(HttpHeaders.Accept, "application/fhir+json; fhirVersion=3.0")
            header(HttpHeaders.Authorization, authorization)
        }
        return json.decodeFromString<ConditionBundle>(response.bodyAsText())
            .entry
            .mapNotNull { it.resource }
            .filter { it.resourceType == "Condition" }
    }

    /** Fetches the medical complaints and prints their names. */
    @Throws(Exception::class)
    suspend fun printConditions() {
        getConditions().forEach { println(it.name) }
    }
}
