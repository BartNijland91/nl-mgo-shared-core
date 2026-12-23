package nl.rijksoverheid.mgo.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import nl.rijksoverheid.mgo.sharedcore.FhirClient
import nl.rijksoverheid.mgo.sharedcore.HealthCategoryGroup
import nl.rijksoverheid.mgo.sharedcore.HealthUiGroup
import nl.rijksoverheid.mgo.sharedcore.MgoCodeableConcept
import nl.rijksoverheid.mgo.sharedcore.MgoCoding
import nl.rijksoverheid.mgo.sharedcore.ReferenceLink
import nl.rijksoverheid.mgo.sharedcore.ZibProblem
import nl.rijksoverheid.mgo.sharedcore.getHealthCategoryGroups
import nl.rijksoverheid.mgo.sharedcore.parseZibProblem
import nl.rijksoverheid.mgo.sharedcore.zibProblemCard
import nl.rijksoverheid.mgo.sharedcore.zibProblemSummary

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

private enum class Screen(val title: String, val parent: Screen? = null) {
    Home("Dossier"),
    Conditions("Medische klachten", Home),
    Summary("Samenvatting", Conditions),
    Details("Alle gegevens", Summary),
}

/** The only category with data in this sample. */
private const val CONDITIONS_CATEGORY_ID = "problems"

private const val ORGANIZATION_NAME = "Mocky hospital"

private sealed interface LoadState {
    data object Loading : LoadState
    data class Loaded(val problems: List<ZibProblem>) : LoadState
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
    val groups = remember { getHealthCategoryGroups() }
    var screen by remember { mutableStateOf(Screen.Home) }
    val state by produceState<LoadState>(LoadState.Loading, screen != Screen.Home) {
        value = LoadState.Loading
        // Download each time the user opens the conditions.
        if (screen == Screen.Home) return@produceState
        value = try {
            val conditions = FhirClient(AUTHORIZATION, DVA_TARGET).getConditions()
            LoadState.Loaded(conditions.map(::parseZibProblem))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadState.Failed(e.message)
        }
    }
    var selected by remember { mutableStateOf<ZibProblem?>(null) }
    val summary = selected?.let { zibProblemSummary(it, ORGANIZATION_NAME) }
    val goBack = { screen = screen.parent ?: Screen.Home }
    BackHandler(enabled = screen.parent != null, onBack = goBack)

    key(screen) {
        val title = summary?.label.takeIf { screen == Screen.Summary } ?: screen.title
        ScreenLayout(title, onBack = goBack.takeIf { screen.parent != null }) {
            val current = state
            when {
                screen == Screen.Home -> groups.forEach { group ->
                    HealthCategorySection(group, onConditionsClick = { screen = Screen.Conditions })
                }
                screen == Screen.Summary ->
                    summary?.children?.forEach { SummaryGroup(it, onDetailsClick = { screen = Screen.Details }) }
                screen == Screen.Details -> selected?.let { ProblemCard(it) }
                current is LoadState.Loaded -> ConditionCards(current.problems) {
                    selected = it
                    screen = Screen.Summary
                }
                current is LoadState.Failed ->
                    Text(text = "Ophalen mislukt: ${current.message}", color = MaterialTheme.colorScheme.error)
                else -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun HealthCategorySection(group: HealthCategoryGroup, onConditionsClick: () -> Unit) {
    SectionTitle(group.heading)
    group.categories.forEach { category ->
        TitleCard(
            title = category.heading,
            subtitle = category.shortDescription,
            onClick = onConditionsClick.takeIf { category.id == CONDITIONS_CATEGORY_ID },
        )
    }
}

@Composable
private fun TitleCard(title: String, subtitle: String?, onClick: (() -> Unit)? = null) {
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

@Composable
private fun ConditionCards(problems: List<ZibProblem>, onClick: (ZibProblem) -> Unit) {
    if (problems.isEmpty()) Text("Geen gegevens gevonden")
    problems.forEach { problem ->
        val card = zibProblemCard(problem, ORGANIZATION_NAME)
        TitleCard(title = card.title, subtitle = card.description, onClick = { onClick(problem) })
    }
}

@Composable
private fun SummaryGroup(group: HealthUiGroup, onDetailsClick: () -> Unit) {
    group.label?.let { SectionTitle(it) }
    val (links, fields) = group.children.partition { it is ReferenceLink }
    if (fields.isNotEmpty()) ContentCard { fields.forEach { Field(it.label, it.text) } }
    links.forEach {
        Button(onClick = onDetailsClick, modifier = Modifier.fillMaxWidth()) { Text(it.label) }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun ScreenLayout(title: String, onBack: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (onBack != null) TextButton(onClick = onBack) { Text("Terug") }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        content()
    }
}

@Composable
private fun ContentCard(onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(16.dp),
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
