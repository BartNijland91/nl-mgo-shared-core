@file:OptIn(ExperimentalJsExport::class)

package nl.rijksoverheid.mgo.sharedcore

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/**
 * All fields of the zib, with the same result as `uiSchema` for `zibProblem` in the MGO web app. The web app generates
 * it from the zib and sorts the fields by label.
 */
@JsExport
fun zibProblemDetails(problem: ZibProblem): HealthUiSchema {
    val bodySites = problem.bodySite.orEmpty()
    // If any body site has a laterality, each one is shown by itself: in a group if it has one.
    val (grouped, ungrouped) = bodySites.partition { it.laterality.isNotEmpty() }
    val bodySiteFields = if (grouped.isEmpty()) {
        listOf(multipleValues(BODY_SITE_ID, BODY_SITE_LABEL, bodySites.map { it.toDetailsValue() }))
    } else {
        ungrouped.map { singleValue(BODY_SITE_ID, BODY_SITE_LABEL, it.toDetailsValue()) }
    }

    return HealthUiSchema(
        label = ZIB_PROBLEM_LABEL,
        children = listOf(HealthUiGroup(children = problem.toFields(bodySiteFields))) + grouped.map { it.toGroup() },
    )
}

private const val BODY_SITE_ID = "$ZIB_PROBLEM_ID.body_site"
private const val BODY_SITE_LABEL = "Locatie in het lichaam"

private fun ZibProblem.toFields(bodySiteFields: List<UiElement>): List<UiElement> = listOf(
    singleValue("$ZIB_PROBLEM_ID.code", "Aandoening", code?.toDetailsValue()),
    singleValue("$ZIB_PROBLEM_ID.abatement_date_time", "Einddatum", abatementDateTime?.toDetailsValue()),
    multipleValues("$ZIB_PROBLEM_ID.note", "Extra uitleg", note?.map { DisplayValue(it.text) }),
    multipleValues("$ZIB_PROBLEM_ID.identifier", "Identificatie", identifier?.map { DisplayValue(it.value) }),
) + bodySiteFields + listOf(
    referenceValue("$ZIB_PROBLEM_ID.subject", "Onderwerp", subject),
    singleValue(
        "$ZIB_PROBLEM_ID.clinical_status.problem_status_codelist",
        "Probleemstatus",
        clinicalStatus.problemStatusCodelist?.toDetailsValue(),
    ),
    multipleValues("$ZIB_PROBLEM_ID.category", "Soort klacht", category?.map { it.toDetailsValue() }),
    singleValue("$ZIB_PROBLEM_ID.onset_date_time", "Startdatum", onsetDateTime?.toDetailsValue()),
    referenceValue("$ZIB_PROBLEM_ID.asserter", "Vastgelegd door (zorgverlener)", asserter),
    singleValue(
        "$ZIB_PROBLEM_ID.verification_status.verificatie_status_codelijst",
        "Verificatie status codelijst",
        verificationStatus.verificatieStatusCodelijst?.toDetailsValue(),
    ),
)

private fun ZibProblemBodySite.toGroup() = HealthUiGroup(
    id = BODY_SITE_ID,
    label = BODY_SITE_LABEL,
    children = laterality.map { singleValue("$BODY_SITE_ID.laterality", "Aangedane kant", it.toDetailsValue()) } +
        singleValue(BODY_SITE_ID, BODY_SITE_LABEL, toDetailsValue()),
)

private fun ZibProblemBodySite.toDetailsValue() = MgoCodeableConcept(text, coding).toDetailsValue()

private fun MgoCodeableConcept.toDetailsValue() = toDisplayValue(withSystem = true)

private fun MgoDateTime.toDetailsValue() = DisplayValue(formatDate(value, detailed = true))
