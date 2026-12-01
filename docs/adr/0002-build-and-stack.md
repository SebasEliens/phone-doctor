# 0002. Build setup and library choices for M0

- Status: accepted
- Date: 2026-11-30

## Context

The stack (Kotlin, Compose, Material 3, Hilt, Room, WorkManager, DataStore, Vico, LiteRT) was given. Several
variants had to be picked; versions were checked against Google Maven, Maven Central and the Gradle Plugin
Portal on 2026-11-30, stable releases only.

## Decision

- **Build:** Gradle 9.9.3 (wrapper, checksum-pinned), AGP 9.5.3 with AGP's built-in Kotlin support (no
  `kotlin-android` plugin), Kotlin 2.4.21, KSP 2.3.14. Shared configuration lives in convention plugins in
  `build-logic/` and all versions in `gradle/libs.versions.toml`.
- **SDK levels:** minSdk 31, compileSdk 37 with minor API level 2 (latest stable platform), targetSdk 37.
  Bytecode targets Java 17; Gradle runs on JDK 21.
- **Navigation 3** (`androidx.navigation3` 1.2.2) rather than Navigation Compose 2.x: the back stack is plain
  state owned by the app, which suits unidirectional data flow. Feature modules expose `NavKey`s; `app` owns the stack.
- **Room 3** (`androidx.room3` 3.0.3) rather than Room 2.8: coroutine-first API and `SQLiteDriver` abstraction.
  Fewer samples exist online, so APIs are checked against the artifacts. Uses the framework SQLite driver
  (`androidx.sqlite:sqlite-framework`) to avoid shipping a bundled native SQLite.
- **Tests:** JUnit Jupiter 6 in pure-JVM modules (`core/model`, `core/estimation`) for parameterized tests on
  synthetic data; JUnit 4 in Android modules because Robolectric only runs on the JUnit 4 runner. Truth,
  Turbine and kotlinx-coroutines-test throughout.
- **Static analysis:** ktlint 1.8.0 via the jlleitschuh plugin 14.2.0 (`ktlint_official` style) and detekt
  1.23.8. detekt 2.0 is still alpha; 1.23.8 embeds Kotlin 2.0, so its classpath is pinned to Kotlin 2.0.21
  (see `build-logic/.../StaticAnalysis.kt`). detekt runs without type resolution. Android lint with
  `abortOnError`.
- **Python:** `analysis/` is a uv project on Python 3.13 (not 3.14/3.15) because TensorFlow/LiteRT wheels
  usually lag the newest CPython.

## Consequences

- When detekt 2.0 is stable, migrate (new plugin id `dev.detekt`) and drop the Kotlin pin.
- The detekt 1.23.8 Gradle plugin uses Gradle APIs deprecated for Gradle 10/11
  (`Configuration.setVisible`, `ReportingExtension.file`); move to detekt 2.x before Gradle 10.
- Room 3 has no migration from Room 2 to worry about since this is a new database.
