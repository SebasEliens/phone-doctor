package io.github.sebaseliens.phonedoctor.feature.battery

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Everything the battery screen renders. The screen is a pure function of this state. */
sealed interface BatteryUiState {
    data object NoData : BatteryUiState
}

@HiltViewModel
class BatteryViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow<BatteryUiState>(BatteryUiState.NoData)
        val uiState: StateFlow<BatteryUiState> = _uiState.asStateFlow()
    }
