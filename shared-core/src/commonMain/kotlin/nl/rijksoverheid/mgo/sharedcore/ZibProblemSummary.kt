@file:OptIn(ExperimentalJsExport::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

private const val ID = "r3.zib_problem"

/** Port of `summary` for `zibProblem` in the MGO web app. */
@JsExport
fun zibProblemSummary(problem: ZibProblem, organizationName: String?): HealthUiSchema = HealthUiSchema(
    id = problem.code?.coding?.joinToString { it.display.orEmpty() } ?: ZIB_PROBLEM_LABEL,
    label = zibProblemCard(problem, organizationName).title,
    children = listOf(
        HealthUiGroup(
            children = listOfNotNull(
                singleValue("$ID.code", "Aandoening", problem.code?.toDisplayValue()),
                multipleValues(
                    "$ID.body_site",
                    "Locatie in het lichaam",
                    problem.bodySite?.map { MgoCodeableConcept(it.text, it.coding).toDisplayValue() },
                ),
                singleValue(
                    "$ID.clinical_status",
                    "Status",
                    problem.clinicalStatus.problemStatusCodelist?.toDisplayValue(),
                ),
                problem.note?.takeIf { it.isNotEmpty() }?.let { notes ->
                    multipleValues("$ID.note", "Extra uitleg", notes.map { DisplayValue(it.text) })
                },
            ),
        ),
        HealthUiGroup(
            id = "summary.$ID.group_period_of_time",
            label = "Periode",
            children = listOf(
                singleValue("$ID.onset_date_time", "Startdatum", problem.onsetDateTime?.toDisplayValue()),
                singleValue("$ID.abatement_date_time", "Einddatum", problem.abatementDateTime?.toDisplayValue()),
            ),
        ),
        HealthUiGroup(
            id = "summary.group_recorded_by",
            label = "Vastgelegd door",
            children = listOf(
                singleValue("summary.organization", "Zorgaanbieder", DisplayValue(organizationName)),
            ),
        ),
        HealthUiGroup(
            id = "Opties",
            label = "Opties",
            excludeFromPrint = true,
            children = listOf(ReferenceLink("summary.show_details", "Bekijk alle gegevens", problem.referenceId)),
        ),
    ),
)

private fun MgoDateTime.toDisplayValue() = DisplayValue(formatDate(value))
