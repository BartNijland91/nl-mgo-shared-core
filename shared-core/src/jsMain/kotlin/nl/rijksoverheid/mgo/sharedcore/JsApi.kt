@file:OptIn(ExperimentalJsExport::class, DelicateCoroutinesApi::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.promise
import kotlin.js.Promise

@JsExport
@JsName("FhirClient")
class JsFhirClient(authorization: String, dvaTarget: String) {
    private val client = FhirClient(authorization, dvaTarget)

    fun getConditions(): Promise<Array<Condition>> = GlobalScope.promise {
        client.getConditions().toTypedArray()
    }

    fun getConditionsResponse(): Promise<ConditionsResponse> = GlobalScope.promise { client.getConditionsResponse() }

    fun printConditions(): Promise<Unit> = GlobalScope.promise { client.printConditions() }
}
