package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Everything the dashboard screen renders. The screen is a pure function of this state. */
sealed interface DashboardUiState {
    data object NoData : DashboardUiState
}

@HiltViewModel
class DashboardViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.NoData)
        val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    }
