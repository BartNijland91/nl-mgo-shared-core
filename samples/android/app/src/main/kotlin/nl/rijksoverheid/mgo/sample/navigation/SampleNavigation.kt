package nl.rijksoverheid.mgo.sample.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.ViewModelStoreProvider
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import nl.rijksoverheid.mgo.sample.home.HomeScreen
import nl.rijksoverheid.mgo.sample.home.HomeViewModel
import nl.rijksoverheid.mgo.sample.records.RecordsScreen
import nl.rijksoverheid.mgo.sample.records.RecordsUiState
import nl.rijksoverheid.mgo.sample.records.RecordsViewModel
import nl.rijksoverheid.mgo.sample.records.SchemaScreen
import nl.rijksoverheid.mgo.sharedcore.HealthRecord

@Serializable
private data object Home : NavKey

@Serializable
private data object Records : NavKey

@Serializable
private data class Summary(val index: Int) : NavKey

@Serializable
private data class Details(val index: Int) : NavKey

private const val RECORDS_CONTENT_KEY = "records"

/** Connects the screens to their view models and to each other. */
@Composable
fun SampleNavigation() {
    val backStack = rememberNavBackStack(Home)
    val viewModelStoreProvider = rememberViewModelStoreProvider()
    val slideDistance = with(LocalDensity.current) { ActivitySlideDistance.roundToPx() }

    // Only the top screen can navigate, so that a quick second tap does nothing.
    fun open(from: NavKey, to: NavKey) {
        if (backStack.last() == from) backStack.add(to)
    }

    fun close(screen: NavKey) {
        if (backStack.last() == screen) backStack.removeAt(backStack.lastIndex)
    }

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(viewModelStoreProvider),
        ),
        // The back gesture keeps the default transition, which follows the finger.
        transitionSpec = { activityOpenTransition(slideDistance) },
        popTransitionSpec = { activityCloseTransition(slideDistance) },
        entryProvider = entryProvider {
            entry<Home> { key ->
                val viewModel = viewModel<HomeViewModel>()
                HomeScreen(viewModel.title, viewModel.groups, onOpenRecords = { open(key, Records) })
            }
            entry<Records>(clazzContentKey = { RECORDS_CONTENT_KEY }) { key ->
                val viewModel = viewModel<RecordsViewModel>()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                RecordsScreen(
                    title = viewModel.title,
                    uiState = uiState,
                    onOpenRecord = { index -> open(key, Summary(index)) },
                    onBack = { close(key) },
                )
            }
            entry<Summary> { key ->
                val summary = recordsViewModel(viewModelStoreProvider).record(key.index)?.summary
                SchemaScreen(
                    title = summary?.label.orEmpty(),
                    schema = summary,
                    onLinkClick = { open(key, Details(key.index)) },
                    onBack = { close(key) },
                )
            }
            entry<Details> { key ->
                val viewModel = recordsViewModel(viewModelStoreProvider)
                SchemaScreen(
                    title = viewModel.detailsTitle,
                    schema = viewModel.record(key.index)?.details,
                    onLinkClick = {},
                    onBack = { close(key) },
                )
            }
        },
    )
}

/** The view model of the records screen, which stays below the summary and details on the back stack. */
@Composable
private fun recordsViewModel(viewModelStoreProvider: ViewModelStoreProvider): RecordsViewModel =
    viewModel(rememberViewModelStoreOwner(RECORDS_CONTENT_KEY, viewModelStoreProvider))

/** The record at [index], or `null` while the records are loading again after Android has stopped the app. */
@Composable
private fun RecordsViewModel.record(index: Int): HealthRecord? {
    val state by uiState.collectAsStateWithLifecycle()
    return (state as? RecordsUiState.Loaded)?.records?.getOrNull(index)
}
