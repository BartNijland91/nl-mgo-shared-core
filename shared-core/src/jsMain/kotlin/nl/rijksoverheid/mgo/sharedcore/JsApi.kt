@file:OptIn(ExperimentalJsExport::class, DelicateCoroutinesApi::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.promise
import kotlin.js.Promise

private val client by lazy { PostsClient() }

@JsExport
class Post internal constructor(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String,
)

@JsExport
fun getPost(): Promise<Post> = GlobalScope.promise {
    client.getPost().let { Post(it.userId, it.id, it.title, it.body) }
}

@JsExport
fun printPost(): Promise<Unit> = GlobalScope.promise { client.printPost() }
