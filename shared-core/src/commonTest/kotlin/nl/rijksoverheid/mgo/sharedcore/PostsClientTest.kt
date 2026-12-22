package nl.rijksoverheid.mgo.sharedcore

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PostsClientTest {
    private fun engine(json: String, status: HttpStatusCode = HttpStatusCode.OK) = MockEngine {
        respond(json, status, headersOf(HttpHeaders.ContentType, "application/json; charset=utf-8"))
    }

    @Test
    fun getPostRequestsAndParsesThePost() = runTest {
        val engine = engine("""{"userId":1,"id":2,"title":"title","body":"line 1\nline 2","extra":true}""")

        val post = PostsClient(engine).getPost()

        assertEquals(Posts(userId = 1, id = 2, title = "title", body = "line 1\nline 2"), post)
        val request = engine.requestHistory.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("https://jsonplaceholder.typicode.com/posts/1", request.url.toString())
    }

    @Test
    fun getPostFailsOnHttpError() = runTest {
        assertFailsWith<ServerResponseException> {
            PostsClient(engine("{}", HttpStatusCode.InternalServerError)).getPost()
        }
    }
}
