package nl.rijksoverheid.mgo.sample.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import nl.rijksoverheid.mgo.sample.theme.SampleTheme

@Composable
fun TitleCard(title: String, subtitle: String?, onClick: (() -> Unit)? = null) {
    ContentCard(onClick = onClick) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            if (subtitle != null) Text(text = subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@PreviewLightDark
@Composable
private fun TitleCardPreview() {
    SampleTheme { TitleCard("Medische klachten", "Aandoeningen, klachten en diagnoses", onClick = {}) }
}
