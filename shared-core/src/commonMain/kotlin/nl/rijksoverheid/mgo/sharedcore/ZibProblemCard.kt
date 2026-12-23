@file:OptIn(ExperimentalJsExport::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

internal const val ZIB_PROBLEM_ID = "r3.zib_problem"
internal const val ZIB_PROBLEM_LABEL = "Medische klacht"

/** What a card in a list of zibs shows. */
@JsExport
data class HcimCardDetails(
    val title: String,
    val description: String? = null,
)

/** Port of `card` for `zibProblem` in the MGO web app. */
@JsExport
fun zibProblemCard(problem: ZibProblem, organizationName: String?): HcimCardDetails =
    HcimCardDetails(
        title = problem.code?.toDisplayValue()?.display ?: ZIB_PROBLEM_LABEL,
        description = organizationName,
    )
