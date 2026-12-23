package nl.rijksoverheid.mgo.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import nl.rijksoverheid.mgo.sharedcore.Condition
import nl.rijksoverheid.mgo.sharedcore.FhirClient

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

private sealed interface ConditionsState {
    data object Loading : ConditionsState
    data class Loaded(val conditions: List<Condition>) : ConditionsState
    data class Failed(val message: String?) : ConditionsState
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                ConditionsScreen()
            }
        }
    }
}

@Composable
private fun ConditionsScreen() {
    val state by produceState<ConditionsState>(ConditionsState.Loading) {
        value = try {
            ConditionsState.Loaded(FhirClient(AUTHORIZATION, DVA_TARGET).getConditions())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ConditionsState.Failed(e.message)
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 24.dp),
        ) {
            Text(
                text = "Shared Core",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Android sample · OkHttp",
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ConditionsCard(state)
        }
    }
}

@Composable
private fun ConditionsCard(state: ConditionsState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        when (state) {
            ConditionsState.Loading -> CircularProgressIndicator(
                modifier = Modifier.padding(24.dp).align(Alignment.CenterHorizontally),
            )
            is ConditionsState.Failed -> Text(
                text = "Failed to fetch conditions: ${state.message}",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.error,
            )
            is ConditionsState.Loaded -> {
                if (state.conditions.isEmpty()) {
                    Text(text = "No conditions found", modifier = Modifier.padding(16.dp))
                }
                state.conditions.forEachIndexed { index, condition ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                    ConditionRow(condition)
                }
            }
        }
    }
}

@Composable
private fun ConditionRow(condition: Condition) {
    Column(
        modifier = Modifier.padding(16.dp).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Field("Name:", condition.name)
        Field("Onset:", condition.onsetDateTime)
        Field("ID:", condition.id)
    }
}

@Composable
private fun Field(label: String, value: String?) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = value ?: "Unknown", style = MaterialTheme.typography.bodyLarge)
    }
}
