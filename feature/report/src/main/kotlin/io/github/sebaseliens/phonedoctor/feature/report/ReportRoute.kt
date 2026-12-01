package io.github.sebaseliens.phonedoctor.feature.report

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Navigation 3 key for the report screen. Serializable so the back stack survives process death. */
@Serializable
data object ReportRoute : NavKey
