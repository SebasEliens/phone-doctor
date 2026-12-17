# 0003. Device scope, platform and method choices for the horizon

- Status: accepted
- Date: 2026-12-17

## Context

The roadmap sets a horizon: the app reaches the expected verdict of every field case on the phone, without a
laptop or adb. A technical design review listed ten choices that the milestones M1 to M5 depend on, each with
options and a recommendation. The owner accepted every recommendation. The same review round produced a UI
proposal; the owner's answers to its open questions are recorded here too.

Sources the review relied on: the
[BatteryManager reference](https://developer.android.com/reference/android/os/BatteryManager),
the [MotionEvent reference](https://developer.android.com/reference/android/view/MotionEvent),
[foreground-service start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start),
the [/e/OS device page for the Fairphone (Gen. 6)](https://doc.e.foundation/devices/FP6/),
[e Foundation issue 8795](https://gitlab.e.foundation/e/backlog/-/issues/8795) on the missing charge limit, and the
[F-Droid inclusion policy](https://f-droid.org/docs/Inclusion_Policy/).

## Decision

1. **Device scope.** The horizon covers the Fairphone (Gen. 6) and Gen. 6+ only. Everything specific to the
   phone lives in one `DeviceProfile` (`core/model`): battery design capacity, touch-panel size, front-camera
   closest focus, and the spare-part and repair-guide links per module. Another phone gets the battery logger
   and a notice that it has no profile, never a guessed verdict.
2. **Operating system.** The app supports stock Fairphone OS and /e/OS by depending on nothing from Google
   Play services. Development and validation happen on stock; one /e/OS smoke test runs before the M5
   release. The FC-001 detector learns a charge cap from the sessions and does not assume one exists, because
   /e/OS on the Gen. 6 was reported without the 80% limit.
3. **LiteRT.** The unused `litert` entry is removed from `gradle/libs.versions.toml` until a model exists.
4. **M1 sampling.** WorkManager periodic work at its 15-minute floor reads `CHARGE_COUNTER`, which is already
   an integral, so a capacity segment needs only its two ends. No foreground service. The M1 ADR confirms this
   by measurement on the device.
5. **M2 touch capture.** The touch probe reads `MotionEvent` in a plain Android `View` hosted in Compose, for
   contact size, batched history, timestamps and `FLAG_CANCELED`.
6. **M3 camera.** The camera probe uses CameraX with Camera2 interop for manual focus. The owner approved the
   new dependency; it is added in M3, not before.
7. **Maths.** `core/estimation` uses hand-written Kotlin; no maths library. Revisit if M4 needs a general
   optimiser.
8. **Verdicts.** A per-module Bayesian update with a hand-set likelihood ratio per evidence item, kept as a
   table in the repository with the field cases as its tests. The report states that calibration is not yet
   measured.
9. **Battery reference.** 4300 mAh, the capacity the phone's own fuel gauge uses, is the design capacity in the
   profile. Fairphone's spec-sheet figure of 4415 mAh is recorded beside it.
10. **FC-003 without a baseline.** M3 judges the front camera by autofocus lock and reported focus distance
    against the known target distance, which needs no earlier measurement. A reference from a second, healthy
    Gen. 6 follows in M5.

UI decisions:

- Three tabs: Health, Check-ups and Battery. The parts report is not a tab; Health, part details and check-up
  results open it.
- Main screens show the likelihood word and its percentage range together, for example "Likely · 65–90%".
- The app asks the user whether they set a charge limit when charges stop at one level.
- Spare-part links name Fairphone's shop.
- Until real collectors exist, every screen reads `PhoneHealthRepository` from `core/data`, which is bound to
  sample data modelled on the field cases. Shared verdict widgets live in a new `core/ui` module, because
  features never depend on each other.

## Consequences

- A second phone model becomes a new `DeviceProfile` plus its touch geometry, not a code change across
  features.
- Nothing in the build may pull in Play services; check every new dependency for it.
- The touch probe is the one screen not written in pure Compose.
- Replacing the sample repository with the real one is a change to one Hilt binding in `core/data`.
- Revisit decision 1 when a second device or tester appears, and decision 8 when there are enough field cases
  to measure calibration.
