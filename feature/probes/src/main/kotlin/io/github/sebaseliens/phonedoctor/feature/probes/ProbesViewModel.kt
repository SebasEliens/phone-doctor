package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Everything the probes screen renders. The screen is a pure function of this state. */
sealed interface ProbesUiState {
    data object NoData : ProbesUiState
}

@HiltViewModel
class ProbesViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow<ProbesUiState>(ProbesUiState.NoData)
        val uiState: StateFlow<ProbesUiState> = _uiState.asStateFlow()
    }
