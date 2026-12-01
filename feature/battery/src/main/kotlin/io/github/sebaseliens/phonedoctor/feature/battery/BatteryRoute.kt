package io.github.sebaseliens.phonedoctor.feature.battery

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Navigation 3 key for the battery screen. Serializable so the back stack survives process death. */
@Serializable
data object BatteryRoute : NavKey
