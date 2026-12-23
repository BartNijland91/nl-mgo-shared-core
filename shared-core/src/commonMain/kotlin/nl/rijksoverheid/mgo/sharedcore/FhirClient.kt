package nl.rijksoverheid.mgo.sharedcore

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonPrimitive
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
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
    @Throws(Exception::class)
    suspend fun getConditions(): List<Condition> = getConditionsResponse().conditions

    /** Like [getConditions], but also returns the JSON of the full FHIR response. */
    @OptIn(ExperimentalUuidApi::class)
    @Throws(Exception::class)
    suspend fun getConditionsResponse(): ConditionsResponse {
        val response = httpClient.get("$FHIR_BASE_URL/Condition") {
            header("X-MGO-HEALTHCARE-MEDMIJ-ID", "mocky.hospital")
            header("X-MGO-DATASERVICE-ID", "48")
            header("X-MGO-DVA-TARGET", dvaTarget)
            header("X-Correlation-ID", Uuid.random().toString())
            header(HttpHeaders.Accept, "application/fhir+json; fhirVersion=3.0")
            header(HttpHeaders.Authorization, authorization)
        }
        // Decode only the conditions: other resources can have the same properties with different types.
        val body = json.parseToJsonElement(response.bodyAsText())
        val conditions = json.decodeFromJsonElement<Bundle>(body)
            .entry
            .mapNotNull { it.resource }
            .filter { it["resourceType"]?.jsonPrimitive?.content == "Condition" }
            .map { json.decodeFromJsonElement<Condition>(it) }
        return ConditionsResponse(body.format(), conditions)
    }

    /** Fetches the medical complaints and prints their names. */
    @Throws(Exception::class)
    suspend fun printConditions() {
        getConditions().forEach { println(it.name) }
    }
}

@OptIn(ExperimentalJsExport::class)
@JsExport
data class ConditionsResponse(
    /** The full response, formatted for reading. */
    val json: String,
    val conditions: List<Condition>,
)

/** Formats JSON for reading. Unlike `prettyPrint`, this keeps the notation of numbers: `1.50` does not become `1.5`. */
private fun JsonElement.format(indent: String = ""): String {
    val inner = "$indent  "
    return when {
        this is JsonObject && isNotEmpty() ->
            entries.joinToString(",\n", "{\n", "\n$indent}") { (key, value) ->
                "$inner${JsonPrimitive(key)}: ${value.format(inner)}"
            }
        this is JsonArray && isNotEmpty() ->
            joinToString(",\n", "[\n", "\n$indent]") { inner + it.format(inner) }
        else -> toString()
    }
}

@Serializable
private data class Bundle(val entry: List<Entry> = emptyList()) {
    @Serializable
    data class Entry(val resource: JsonObject? = null)
}
