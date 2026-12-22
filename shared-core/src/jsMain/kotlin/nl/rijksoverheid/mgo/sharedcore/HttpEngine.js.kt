package nl.rijksoverheid.mgo.sharedcore

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js

internal actual fun platformHttpEngine(): HttpClientEngine = Js.create()
