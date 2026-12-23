package nl.rijksoverheid.mgo.sample.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nl.rijksoverheid.mgo.sharedcore.FhirClient
import nl.rijksoverheid.mgo.sharedcore.getHealthCategoryGroups
import nl.rijksoverheid.mgo.sharedcore.getUiTexts

/** Downloads the records when the user opens them, and keeps them for the summary and details. */
class RecordsViewModel : ViewModel() {
    val title: String = getHealthCategoryGroups().flatMap { it.categories }.first { it.hasRecords }.heading
    val detailsTitle: String = getUiTexts().detailsTitle

    private val _uiState = MutableStateFlow<RecordsUiState>(RecordsUiState.Loading)
    val uiState: StateFlow<RecordsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val result = FhirClient().getMedicalRecords()
            val message = result.message
            _uiState.value = if (message == null) {
                RecordsUiState.Loaded(result.records)
            } else {
                RecordsUiState.Message(message, result.isError)
            }
        }
    }
}
