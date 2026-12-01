package io.github.sebaseliens.phonedoctor

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Hilt's dependency graph is rooted here (the Application-scoped "SingletonComponent"). */
@HiltAndroidApp
class PhoneDoctorApplication : Application()
