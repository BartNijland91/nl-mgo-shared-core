package nl.rijksoverheid.mgo.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import nl.rijksoverheid.mgo.sharedcore.FhirClient
import nl.rijksoverheid.mgo.sharedcore.MgoCodeableConcept
import nl.rijksoverheid.mgo.sharedcore.MgoCoding
import nl.rijksoverheid.mgo.sharedcore.ZibProblem
import nl.rijksoverheid.mgo.sharedcore.parseZibProblem

// Values for the MGO test environment.
private const val AUTHORIZATION = "Basic bWdvOmhlYWx0aHlvdmVyemljaHQ="
private const val DVA_TARGET =
    "eyJhbGciOiAiUlNBLU9BRVAtMjU2IiwgImVuYyI6ICJBMjU2R0NNIn0.kGfK3bfIskucdy1fi8c8XKFlaWclfSf9aDGgV9ayA6vIKU0TSlnWBgt4iFmduD5DDKlYZ6i3rIlrdYeXGaIj38x_qK3IVE8C9-_w7eK5dJYH8jbzsfRZgY2sZOhgkGq3SpE4nrDMqAL4QOpRLG7SnP3rCEAiodXCUt0-f6iHSltcV1xKWP2BQf4-oihVvG3zZTWGQphwIXauL4tZaIdMFkkOmPeDVaaQyL9dy0mdDDxjNjF_dy5Y4VVvzLkVfhk9zwDlQpuBy3vHPr-YhZNowPfixZ1TlqoIpH63x-g-yRjj-numtbDw2z5nhvy5Absf3GTPcWT9ejMQY1sPuyDNJw.A_7fmZMFQycV7u8r.W66e-GQVC6MgMzoajjUhXQOFhuU11adSWEQoTpC4PFnKElFIgL7NBlqYf6zVhjHN7YKRHR6toKiU1CNNiNlXNsSG7QKM_MgORbSuo0KLwea8DC0J1i0AlKXkxiZblYdGCS3-ZXcAwSG4RDZf2z3_hK6qdtnc2_aQv8wFaoFCw9crV5KGT93yle6ApsxRVQSjFDTgju-jXS2vB3bSbw-vxM2uXN72m02Nk_IyX9nwrXw22XdETJTQPL-BOk9LPcb1vtj5VQyv_BTlh6r2U8hJjIJSM3362nlJOGiZnfEXktM.c02sMQZW_l7A90zCQB_Oqw"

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

private enum class Screen(val title: String) {
    Home("Shared Core"),
    FhirResponse("FHIR-response"),
    Problems("Alle gegevens"),
}

private sealed interface LoadState {
    data object Loading : LoadState
    data class Loaded(val fhirJson: String, val problems: List<ZibProblem>) : LoadState
    data class Failed(val message: String?) : LoadState
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SampleApp()
                }
            }
        }
    }
}

@Composable
private fun SampleApp() {
    val state by produceState<LoadState>(LoadState.Loading) {
        value = try {
            val response = FhirClient(AUTHORIZATION, DVA_TARGET).getConditionsResponse()
            LoadState.Loaded(response.json, response.conditions.map(::parseZibProblem))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadState.Failed(e.message)
        }
    }
    var screen by remember { mutableStateOf(Screen.Home) }
    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }

    when (val current = state) {
        LoadState.Loading -> ScreenLayout(Screen.Home) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        is LoadState.Failed -> ScreenLayout(Screen.Home) {
            Text(text = "Ophalen mislukt: ${current.message}", color = MaterialTheme.colorScheme.error)
        }
        is LoadState.Loaded -> when (screen) {
            Screen.Home -> ScreenLayout(screen) {
                Button(onClick = { screen = Screen.FhirResponse }, modifier = Modifier.fillMaxWidth()) {
                    Text("Toon FHIR-response")
                }
                Button(onClick = { screen = Screen.Problems }, modifier = Modifier.fillMaxWidth()) {
                    Text("Toon alle gegevens")
                }
            }
            Screen.FhirResponse -> ScreenLayout(screen, onBack = { screen = Screen.Home }) {
                ContentCard {
                    SelectionContainer {
                        Text(
                            text = current.fhirJson,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
            Screen.Problems -> ScreenLayout(screen, onBack = { screen = Screen.Home }) {
                if (current.problems.isEmpty()) Text("Geen gegevens gevonden")
                current.problems.forEach { ProblemCard(it) }
            }
        }
    }
}

@Composable
private fun ScreenLayout(screen: Screen, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .verticalScroll(remember(screen) { ScrollState(0) })
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (onBack != null) TextButton(onClick = onBack) { Text("Terug") }
        Column {
            Text(
                text = screen.title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = "Android sample · OkHttp", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        content()
    }
}

@Composable
private fun ContentCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

/** Shows the same fields, labels and order as the MGO web app. */
@Composable
private fun ProblemCard(problem: ZibProblem) {
    ContentCard {
        Field("Aandoening", problem.code?.name)
        Field("Einddatum", problem.abatementDateTime?.value)
        Field("Extra uitleg", problem.note?.mapNotNull { it.text }?.joinToString("\n"))
        Field("Identificatie", problem.identifier?.mapNotNull { it.value }?.joinToString())
        Field("Onderwerp", problem.subject?.let { it.display ?: it.reference })
        Field("Probleemstatus", problem.clinicalStatus.problemStatusCodelist?.name)
        Field("Soort klacht", problem.category?.joinToString { it.name })
        Field("Startdatum", problem.onsetDateTime?.value)
        Field("Vastgelegd door (zorgverlener)", problem.asserter?.let { it.display ?: it.reference })
        Field("Verificatie status codelijst", problem.verificationStatus.verificatieStatusCodelijst?.name)
        Field("Aangedane kant", problem.bodySite?.flatMap { it.laterality }?.joinToString { it.name })
        Field("Locatie in het lichaam", problem.bodySite?.joinToString { it.text ?: it.coding.names })
    }
}

@Composable
private fun Field(label: String, value: String?) {
    Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = value.orEmpty().ifEmpty { "Niet ingevuld" }, style = MaterialTheme.typography.bodyLarge)
    }
}

private val MgoCodeableConcept.name: String
    get() = text ?: coding.names

private val List<MgoCoding>.names: String
    get() = mapNotNull { it.display ?: it.code }.joinToString()
