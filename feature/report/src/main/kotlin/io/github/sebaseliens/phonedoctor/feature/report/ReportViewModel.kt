package io.github.sebaseliens.phonedoctor.feature.report

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Everything the report screen renders. The screen is a pure function of this state. */
sealed interface ReportUiState {
    data object NoData : ReportUiState
}

@HiltViewModel
class ReportViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow<ReportUiState>(ReportUiState.NoData)
        val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()
    }
