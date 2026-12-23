package nl.rijksoverheid.mgo.sample.preview

import nl.rijksoverheid.mgo.sharedcore.DisplayValue
import nl.rijksoverheid.mgo.sharedcore.EmptyValue
import nl.rijksoverheid.mgo.sharedcore.HcimCardDetails
import nl.rijksoverheid.mgo.sharedcore.HealthRecord
import nl.rijksoverheid.mgo.sharedcore.HealthUiGroup
import nl.rijksoverheid.mgo.sharedcore.HealthUiSchema
import nl.rijksoverheid.mgo.sharedcore.ReferenceLink
import nl.rijksoverheid.mgo.sharedcore.SingleValue

/** Made-up records for the previews. */
internal val previewRecords: List<HealthRecord> =
    listOf("Fractuur van pols", "Astma", "Slechthorendheid door ouderdom aan beide oren").map(::previewRecord)

private fun previewRecord(name: String): HealthRecord {
    val code = SingleValue("code", "Aandoening", DisplayValue(name))
    val status = SingleValue("status", "Status", DisplayValue("Actief"))
    val start = SingleValue("start", "Startdatum", DisplayValue("5 maart 2001"))
    val end = EmptyValue("end", "Einddatum", "Niet ingevuld")
    return HealthRecord(
        card = HcimCardDetails(name, "Voorbeeldziekenhuis"),
        summary = HealthUiSchema(
            label = name,
            children = listOf(
                HealthUiGroup(children = listOf(code, status)),
                HealthUiGroup(label = "Periode", children = listOf(start, end)),
                HealthUiGroup(
                    label = "Opties",
                    children = listOf(ReferenceLink("details", "Bekijk alle gegevens", "Condition/1")),
                ),
            ),
        ),
        details = HealthUiSchema(
            label = "Medische klacht",
            children = listOf(HealthUiGroup(children = listOf(code, end, status, start))),
        ),
    )
}
