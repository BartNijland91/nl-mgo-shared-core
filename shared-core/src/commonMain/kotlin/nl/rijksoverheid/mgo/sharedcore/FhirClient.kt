package nl.rijksoverheid.mgo.sharedcore

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CancellationException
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

// Values for the MGO test environment.
private const val AUTHORIZATION = "Basic bWdvOmhlYWx0aHlvdmVyemljaHQ="
private const val DVA_TARGET =
    "eyJhbGciOiAiUlNBLU9BRVAtMjU2IiwgImVuYyI6ICJBMjU2R0NNIn0.kGfK3bfIskucdy1fi8c8XKFlaWclfSf9aDGgV9ayA6vIKU0TSlnWBgt4iFmduD5DDKlYZ6i3rIlrdYeXGaIj38x_qK3IVE8C9-_w7eK5dJYH8jbzsfRZgY2sZOhgkGq3SpE4nrDMqAL4QOpRLG7SnP3rCEAiodXCUt0-f6iHSltcV1xKWP2BQf4-oihVvG3zZTWGQphwIXauL4tZaIdMFkkOmPeDVaaQyL9dy0mdDDxjNjF_dy5Y4VVvzLkVfhk9zwDlQpuBy3vHPr-YhZNowPfixZ1TlqoIpH63x-g-yRjj-numtbDw2z5nhvy5Absf3GTPcWT9ejMQY1sPuyDNJw.A_7fmZMFQycV7u8r.W66e-GQVC6MgMzoajjUhXQOFhuU11adSWEQoTpC4PFnKElFIgL7NBlqYf6zVhjHN7YKRHR6toKiU1CNNiNlXNsSG7QKM_MgORbSuo0KLwea8DC0J1i0AlKXkxiZblYdGCS3-ZXcAwSG4RDZf2z3_hK6qdtnc2_aQv8wFaoFCw9crV5KGT93yle6ApsxRVQSjFDTgju-jXS2vB3bSbw-vxM2uXN72m02Nk_IyX9nwrXw22XdETJTQPL-BOk9LPcb1vtj5VQyv_BTlh6r2U8hJjIJSM3362nlJOGiZnfEXktM.c02sMQZW_l7A90zCQB_Oqw"

/** The name of the healthcare provider in the request below. */
private const val ORGANIZATION_NAME = "Mocky hospital"

class FhirClient internal constructor(
    engine: HttpClientEngine,
    private val authorization: String,
    private val dvaTarget: String,
) {
    /** Creates a client for the MGO test environment. */
    constructor() : this(platformHttpEngine(), AUTHORIZATION, DVA_TARGET)

    private val json = Json { ignoreUnknownKeys = true }

    private val httpClient = HttpClient(engine) {
        expectSuccess = true
    }

    /** Fetches the medical complaints as records that are ready to show. Returns failures as a message. */
    suspend fun getMedicalRecords(): HealthRecordsResult = try {
        val records = getConditions().map { it.toHealthRecord(ORGANIZATION_NAME) }
        HealthRecordsResult(records, message = if (records.isEmpty()) "Geen gegevens gevonden" else null)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) { // Ktor throws an Error, not an Exception, when fetch fails in the browser.
        HealthRecordsResult(emptyList(), message = "Ophalen mislukt: ${e.message}", isError = true)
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
