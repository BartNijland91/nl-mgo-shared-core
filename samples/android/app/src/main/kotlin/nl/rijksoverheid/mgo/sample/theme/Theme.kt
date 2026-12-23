package nl.rijksoverheid.mgo.sample.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF154273),
    background = Color(0xFFF3F5F8),
    surfaceContainer = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9EC7F3),
    background = Color(0xFF101418),
    surfaceContainer = Color(0xFF1B2128),
)

@Composable
fun SampleTheme(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
        Surface(modifier = modifier, color = MaterialTheme.colorScheme.background, content = content)
    }
}
