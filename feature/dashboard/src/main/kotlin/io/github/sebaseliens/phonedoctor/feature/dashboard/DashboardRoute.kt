package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Navigation 3 key for the dashboard screen. Serializable so the back stack survives process death. */
@Serializable
data object DashboardRoute : NavKey
