# phone-doctor

**A doctor for modular phones.** phone-doctor watches a phone's health over weeks, runs short guided check-ups,
and tells you which replaceable module is wearing out, how sure it is, and which spare part and repair guide
you need. It is built for the Fairphone (Gen. 6) first.

## Why

A modular phone is only as sustainable as the decision to repair it in time. Today's tools answer narrower questions:

- **One-off pass/fail tests** (manufacturer test menus, Phone Doctor Plus, Pixel Diagnostic) catch a part that
  has already failed, but say nothing about one that is drifting.
- **Battery-only trackers** (AccuBattery and similar) estimate capacity but ignore the other modules.

phone-doctor sets up a **per-device baseline** for each module and uses **statistically honest failure
prediction**: every estimate has an uncertainty, every verdict is a calibrated probability, and every finding
links to the part you can actually swap.

## How it works

1. **Passive logging.** Battery voltage, current, charge counter, temperature, cycle count, thermal status,
   sensor and radio signals, sampled on-device.
2. **Guided probes.** Short tests that need you for a minute: a swept-sine loudspeaker-to-microphone transfer
   function, a touch grid for dead zones, display colour screens, camera dark frames (hot pixels) and flat
   fields (dust), and a flash test.
3. **Physics-informed estimation.** No black box. For example:
   - battery capacity by coulomb counting over partial charges, tracked against cycle count with a Kalman
     filter or Bayesian regression, giving *time to 80% capacity* with a credible interval;
   - internal resistance from ΔV/ΔI at load steps, as an independent ageing signal;
   - change-point detection (Bayesian online change-point, CUSUM) on per-device baselines instead of fixed thresholds;
   - later, a small on-device LiteRT autoencoder over daily multivariate features for anomaly scores.
4. **Parts report.** Modules ranked by probability of degradation, with the signals behind each verdict and
   links to the matching spare part and repair guide.

## Privacy

Everything runs on the phone. The app has **no network permission**, data is excluded from cloud backup, and
export (CSV/JSON) only happens when you ask for it.

## Status

| Milestone | Scope | Status |
|---|---|---|
| M0 | Skeleton: modules, build, DI, navigation, CI, lint, docs | done |
| M1 | Battery logger: sampling into Room, charge sessions, charge curves, CSV export | next |
| M2 | Battery health: capacity and internal resistance with uncertainty, time to 80% | |
| M3 | Guided probes: audio loop, touch grid, display, camera dark frame, flash | |
| M4 | Baselines and anomalies: thermal/charging baselines, change points, first LiteRT model | |
| M5 | Parts report: map findings to Fairphone (Gen. 6) parts, rank, link shop + repair guides | |
| M6 | Optional: on-device LLM explains the report in plain language | |

## Build

Requirements: JDK 21, Android SDK (platform 37.2), [uv](https://docs.astral.sh/uv/) for `analysis/`.

```sh
./gradlew assembleDebug                 # build
./gradlew installDebug                  # install on a connected phone
./gradlew test                          # unit tests
./gradlew ktlintCheck detekt lint       # linters
cd analysis && uv run pytest            # Python side
```

Stack: Kotlin, Jetpack Compose + Material 3, Navigation 3, Hilt, Room 3, WorkManager, DataStore, Vico, LiteRT.
See [AGENTS.md](AGENTS.md) for the module map and conventions, [docs/signals.md](docs/signals.md) for every
signal the app reads, [docs/field-cases.md](docs/field-cases.md) for real faults used as validation targets, and [docs/adr/](docs/adr/) for design decisions.

## License

[Apache License 2.0](LICENSE).

phone-doctor is an independent project and is not affiliated with Fairphone.
