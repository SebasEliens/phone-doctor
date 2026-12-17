# AGENTS.md

Single source of truth for coding agents (Codex, Claude Code, Cursor, Gemini CLI, Copilot, Jules, …).
Tool-specific files only point here. Module-specific notes live in a nested `AGENTS.md` inside that module.

## Project

phone-doctor is an Android app that acts as a "doctor" for modular phones (target: Fairphone (Gen. 6), Android 15+).
It passively logs device-health signals over weeks, runs short guided probes, and estimates which replaceable
module (battery, display, USB-C port + loudspeaker, cameras + earpiece, top unit) is degrading. Every estimate
carries an uncertainty and the signals that drove it. Everything runs on-device; there is no network permission.

## Module map

| Module | Kind | Purpose |
|---|---|---|
| `app/` | Android app | Single activity, Compose shell, Navigation 3, Hilt entry point |
| `core/model/` | Kotlin/JVM | Pure data types: units (value classes), parts, samples, findings |
| `core/data/` | Android lib | Room 3 (`androidx.room3`) time series, DataStore settings, repositories, CSV/JSON export |
| `core/sensing/` | Android lib | Signal collectors (BatteryManager, PowerManager thermal, SensorManager, radio RSSI), WorkManager |
| `core/ui/` | Android lib | Shared Compose widgets every feature uses: likelihood bar and chip, part names, privacy chip |
| `core/estimation/` | Kotlin/JVM | Estimators with uncertainty: capacity, internal resistance, change points, anomalies. **No Android deps.** |
| `feature/dashboard/` | Android lib | Health tab: per-part health overview and part details |
| `feature/battery/` | Android lib | Charge curves, capacity trend (Vico charts) |
| `feature/probes/` | Android lib | Check-ups tab: touch check-up, camera check-up, repair check |
| `feature/report/` | Android lib | Parts report (opened from Health, not a tab): ranked verdicts, links, export |
| `analysis/` | Python (uv) | Notebooks, estimator prototypes, synthetic data, LiteRT model training |
| `docs/` | Markdown | Design notes, `signals.md`, ADRs in `docs/adr/` |
| `build-logic/` | Gradle | Convention plugins (`phonedoctor.*`); module build files stay a few lines |

Dependency direction: `app → feature/* → core/*`; until the collectors exist, `core/data` binds
`PhoneHealthRepository` to sample data (ADR 0003); features never depend on each other; `core/estimation` and
`core/model` depend on nothing Android.

## Commands

```sh
./gradlew assembleDebug                     # build the debug APK
./gradlew test                              # all JVM unit tests (Jupiter in core/model+estimation, JUnit 4 elsewhere)
./gradlew :core:estimation:test             # one module
./gradlew ktlintCheck detekt lint           # all linters (CI runs these)
./gradlew ktlintFormat                      # auto-format Kotlin
./gradlew assembleDebug test ktlintCheck detekt lint -PwarningsAsErrors=true   # exactly what CI runs
./gradlew installDebug                      # install on a connected device/emulator

cd analysis && uv run pytest                # Python tests
cd analysis && uv run ruff check . && uv run ruff format --check .
```

Toolchain: JDK 21 to run Gradle (bytecode targets 17), Android SDK with platform 37.2, `uv` for Python.
Versions live only in `gradle/libs.versions.toml`; never hard-code a version in a module build file.

## Conventions

### Android APIs
- Verify every Android API against developer.android.com before using it (existence, semantics, units,
  permission). Do not trust memory: several battery properties are device-dependent or system-only.
- minSdk is 31. When an API needs a higher level, guard with `Build.VERSION.SDK_INT` and note the level in a
  comment, e.g. `// API 34+: EXTRA_CYCLE_COUNT`.
- A normal app cannot read logcat, `dumpsys` or the true battery state of health. An optional "power mode"
  (READ_LOGS/DUMP granted via adb) may add signals later, but nothing may depend on it.
- Background work obeys WorkManager's 15-minute floor and background-execution limits. Sampling strategy
  decisions are recorded as ADRs in `docs/adr/`.

### Units
- Physical quantities carry units in their names (`currentMicroAmps`, `capacityMah`, `tempDeciCelsius`) or use
  the value classes in `core/model` (`MicroAmps`, `MicroAmpHours`, `MilliVolts`, `DeciCelsius`).
- Store raw values in the units Android reports; convert to SI doubles only inside estimators.

### Estimation
- Estimators are pure functions or small classes in `core/estimation`, with no Android dependencies.
- Every estimator has unit tests on synthetic data with a known ground truth (recover the true parameter
  within the stated uncertainty; check coverage of intervals where practical).
- Every estimate returns value + uncertainty + which signals drove it. A part verdict is a ranked, calibrated
  probability, never a bare "faulty".
- Prototype in `analysis/` first when the maths is non-trivial; port to Kotlin with the same test fixtures.

### Architecture
- Single activity, Compose, Material 3. MVVM with unidirectional data flow: a `@HiltViewModel` exposes one
  `StateFlow<XUiState>`; screens are a stateful `XScreen` wrapper around a stateless `XContent(uiState)`.
- Navigation 3: each feature exposes a `@Serializable data object XRoute : NavKey`; `app` owns the back stack.
- Hilt for DI, Room 3 for time series, DataStore for settings, WorkManager for periodic sampling.

### Privacy
- No network permission. `app/src/main/AndroidManifest.xml` strips `INTERNET` with `tools:node="remove"`;
  do not undo that. All data stays on-device; backup is disabled; export is explicit and user-initiated.
- Never commit real device logs; `analysis/data/raw/` is gitignored.

### Docs
- Keep `docs/signals.md` current: each signal, its API, permission, sampling rate, and which part it informs.
  Any PR that adds or changes a collector updates it.
- Decisions that are hard to reverse get an ADR in `docs/adr/` (copy `docs/adr/template.md`).

### Workflow
- Small PRs, Conventional Commits (`feat(sensing): …`, `fix(estimation): …`, `docs: …`), CI green before merge.
- PR descriptions briefly explain any Android-specific concept involved (lifecycle, permissions, Doze,
  foreground services, …); the maintainer is an experienced developer who is new to Android.
- Ask before adopting a new library or making a choice that would be hard to change later.

## Agent assets

Shared prompts, skills and scripts live in `.agents/` (`.agents/skills/<name>/SKILL.md`,
`.agents/agents/<name>.md`). `.claude/skills` and `.claude/agents` are relative symlinks into it.
