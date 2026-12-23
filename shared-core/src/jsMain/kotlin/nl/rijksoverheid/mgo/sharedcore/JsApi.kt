@file:OptIn(ExperimentalJsExport::class, DelicateCoroutinesApi::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.promise
import kotlin.js.Promise

@JsExport
@JsName("FhirClient")
class JsFhirClient {
    private val client = FhirClient()

    fun getMedicalRecords(): Promise<HealthRecordsResult> = GlobalScope.promise { client.getMedicalRecords() }

    fun getConditions(): Promise<Array<Condition>> = GlobalScope.promise {
        client.getConditions().toTypedArray()
    }

    fun getConditionsResponse(): Promise<ConditionsResponse> = GlobalScope.promise { client.getConditionsResponse() }

    fun printConditions(): Promise<Unit> = GlobalScope.promise { client.printConditions() }
}
