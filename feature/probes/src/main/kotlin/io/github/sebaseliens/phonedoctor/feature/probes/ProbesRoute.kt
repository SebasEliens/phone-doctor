package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Navigation 3 key for the probes screen. Serializable so the back stack survives process death. */
@Serializable
data object ProbesRoute : NavKey
