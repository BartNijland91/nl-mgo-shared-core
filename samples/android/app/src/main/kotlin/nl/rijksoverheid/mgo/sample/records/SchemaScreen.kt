package nl.rijksoverheid.mgo.sample.records

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import nl.rijksoverheid.mgo.sample.components.ContentCard
import nl.rijksoverheid.mgo.sample.components.Field
import nl.rijksoverheid.mgo.sample.components.LoadingIndicator
import nl.rijksoverheid.mgo.sample.components.ScreenLayout
import nl.rijksoverheid.mgo.sample.components.SectionTitle
import nl.rijksoverheid.mgo.sample.preview.previewRecords
import nl.rijksoverheid.mgo.sample.theme.SampleTheme
import nl.rijksoverheid.mgo.sharedcore.HealthUiSchema

/** Shows the summary or the details of a record. */
@Composable
fun SchemaScreen(title: String, schema: HealthUiSchema?, onLinkClick: () -> Unit, onBack: () -> Unit) {
    ScreenLayout(title, onBack) {
        if (schema == null) LoadingIndicator()
        schema?.children?.forEach { group ->
            group.label?.let { SectionTitle(it) }
            if (group.fields.isNotEmpty()) ContentCard { group.fields.forEach { Field(it.label, it.text) } }
            group.links.forEach {
                Button(onClick = onLinkClick, modifier = Modifier.fillMaxWidth()) { Text(it.text) }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SummaryPreview() {
    val summary = previewRecords.first().summary
    SampleTheme { SchemaScreen(summary.label, summary, onLinkClick = {}, onBack = {}) }
}

@PreviewLightDark
@Composable
private fun DetailsPreview() {
    SampleTheme { SchemaScreen("Alle gegevens", previewRecords.first().details, onLinkClick = {}, onBack = {}) }
}
