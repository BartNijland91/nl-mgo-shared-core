@file:OptIn(ExperimentalJsExport::class, DelicateCoroutinesApi::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.promise
import kotlin.js.Promise

@JsExport
@JsName("Condition")
class JsCondition internal constructor(
    val id: String?,
    val name: String?,
    val onsetDateTime: String?,
)

@JsExport
@JsName("FhirClient")
class JsFhirClient(authorization: String, dvaTarget: String) {
    private val client = FhirClient(authorization, dvaTarget)

    fun getConditions(): Promise<Array<JsCondition>> = GlobalScope.promise {
        client.getConditions().map { JsCondition(it.id, it.name, it.onsetDateTime) }.toTypedArray()
    }

    fun printConditions(): Promise<Unit> = GlobalScope.promise { client.printConditions() }
}
