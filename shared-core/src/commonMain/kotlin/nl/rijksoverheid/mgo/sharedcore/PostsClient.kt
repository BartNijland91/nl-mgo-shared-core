package nl.rijksoverheid.mgo.sharedcore

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val POST_URL = "https://jsonplaceholder.typicode.com/posts/1"

class PostsClient internal constructor(engine: HttpClientEngine) {
    constructor() : this(platformHttpEngine())

    private val httpClient = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    /** Fetches the post. Throws on a network failure, HTTP error status or invalid JSON. */
    @Throws(Exception::class)
    suspend fun getPost(): Posts = httpClient.get(POST_URL).body()

    /** Fetches the post and prints its body. */
    @Throws(Exception::class)
    suspend fun printPost() {
        println(getPost().body)
    }
}
