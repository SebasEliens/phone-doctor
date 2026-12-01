package io.github.sebaseliens.phonedoctor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import io.github.sebaseliens.phonedoctor.ui.PhoneDoctorApp
import io.github.sebaseliens.phonedoctor.ui.theme.PhoneDoctorTheme

/** The single activity. All screens are composables swapped by Navigation 3. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhoneDoctorTheme {
                PhoneDoctorApp()
            }
        }
    }
}
