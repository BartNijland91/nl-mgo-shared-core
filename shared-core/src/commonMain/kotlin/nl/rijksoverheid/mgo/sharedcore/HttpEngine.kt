package nl.rijksoverheid.mgo.sharedcore

import io.ktor.client.engine.HttpClientEngine

/** The platform's native HTTP library: OkHttp, URLSession or fetch. */
internal expect fun platformHttpEngine(): HttpClientEngine
