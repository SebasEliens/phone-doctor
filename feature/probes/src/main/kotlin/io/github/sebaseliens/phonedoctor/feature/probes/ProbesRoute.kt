package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Navigation 3 keys for the Check-ups tab. Serializable so the back stack survives process death.

@Serializable
data object ProbesRoute : NavKey

@Serializable
data object TouchCheckRoute : NavKey

@Serializable
data object CameraCheckRoute : NavKey

@Serializable
data object RepairCheckRoute : NavKey
