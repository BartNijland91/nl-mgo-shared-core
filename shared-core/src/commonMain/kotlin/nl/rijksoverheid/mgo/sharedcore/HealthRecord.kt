@file:OptIn(ExperimentalJsExport::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/** Everything an app shows of one health record: apps only have to draw it. */
@JsExport
data class HealthRecord(
    val card: HcimCardDetails,
    val summary: HealthUiSchema,
    val details: HealthUiSchema,
)

@JsExport
data class HealthRecordsResult(
    val records: List<HealthRecord>,
    /** What to show instead of the records, if there are none. */
    val message: String? = null,
    /** Whether [message] describes an error. */
    val isError: Boolean = false,
)

internal fun Condition.toHealthRecord(organizationName: String): HealthRecord {
    val problem = parseZibProblem(this)
    return HealthRecord(
        card = zibProblemCard(problem, organizationName),
        summary = zibProblemSummary(problem, organizationName),
        details = zibProblemDetails(problem),
    )
}
