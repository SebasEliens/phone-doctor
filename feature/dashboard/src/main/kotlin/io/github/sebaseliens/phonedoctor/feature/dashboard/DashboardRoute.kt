package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.navigation3.runtime.NavKey
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import kotlinx.serialization.Serializable

// Navigation 3 keys for the Health tab. Serializable so the back stack survives process death.

@Serializable
data object DashboardRoute : NavKey

@Serializable
data class PartDetailRoute(
    val part: ReplaceablePart,
) : NavKey
