package nl.rijksoverheid.mgo.sample.records

import nl.rijksoverheid.mgo.sharedcore.HealthRecord

sealed interface RecordsUiState {
    data object Loading : RecordsUiState
    data class Loaded(val records: List<HealthRecord>) : RecordsUiState

    /** There are no records to show. */
    data class Message(val text: String, val isError: Boolean) : RecordsUiState
}
