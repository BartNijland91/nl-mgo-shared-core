package nl.rijksoverheid.mgo.sample.records

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import nl.rijksoverheid.mgo.sample.components.LoadingIndicator
import nl.rijksoverheid.mgo.sample.components.ScreenLayout
import nl.rijksoverheid.mgo.sample.components.TitleCard
import nl.rijksoverheid.mgo.sample.preview.previewRecords
import nl.rijksoverheid.mgo.sample.theme.SampleTheme

@Composable
fun RecordsScreen(title: String, uiState: RecordsUiState, onOpenRecord: (index: Int) -> Unit, onBack: () -> Unit) {
    ScreenLayout(title, onBack) {
        when (uiState) {
            RecordsUiState.Loading -> LoadingIndicator()
            is RecordsUiState.Message ->
                Text(uiState.text, color = if (uiState.isError) MaterialTheme.colorScheme.error else Color.Unspecified)
            is RecordsUiState.Loaded -> uiState.records.forEachIndexed { index, record ->
                TitleCard(record.card.title, record.card.description, onClick = { onOpenRecord(index) })
            }
        }
    }
}

private class RecordsUiStateProvider : PreviewParameterProvider<RecordsUiState> {
    override val values = sequenceOf(
        RecordsUiState.Loaded(previewRecords),
        RecordsUiState.Loading,
        RecordsUiState.Message("Geen gegevens gevonden", isError = false),
        RecordsUiState.Message("Ophalen mislukt: geen verbinding", isError = true),
    )
}

@PreviewLightDark
@Composable
private fun RecordsScreenPreview(@PreviewParameter(RecordsUiStateProvider::class) uiState: RecordsUiState) {
    SampleTheme { RecordsScreen("Medische klachten", uiState, onOpenRecord = {}, onBack = {}) }
}
