# Roadmap

## Horizon

**A Fairphone (Gen. 6) owner installs phone-doctor from F-Droid, and the app reaches the expected verdict of
every field case in [field-cases.md](field-cases.md) without a laptop or adb.**

Each part of that sentence is a test:

- **Installs from F-Droid.** The app is released, not only built. F-Droid suits an app with no network
  permission, and its builds are reproducible from this repository.
- **The expected verdict of every field case.** Each case in `field-cases.md` ends with an expected verdict.
  The horizon is met when the app produces that verdict on the device, and when a unit test produces it from
  that case's fixture. A new case that the app cannot yet solve moves the horizon.
- **Without a laptop or adb.** Today every diagnosis is made by hand over adb. The app has to collect the
  evidence itself, inside what a normal app is allowed to read.

## Why the order changed

The first roadmap put battery health first and the probes third. The real faults seen so far on the test device
argue for the reverse:

| Case | Part | Found with | Time to a verdict |
|---|---|---|---|
| FC-001, stuck at 80% | none, a charge-limit setting | `dumpsys battery`, a system property | minutes |
| FC-002, ghost touches | display module | raw touch events while the phone was held, flexed and plugged in | a 6-minute test |
| FC-003, blurry front camera after the display swap (not yet written up) | display module fit, or camera | camera characteristics, user report | not reached |

None of the three cases is battery wear. Android's learned capacity on this phone is 4053 of 4300 mAh. A
battery-health estimate needs months of charge sessions before its interval is narrow enough to act on, while a
guided probe gives a verdict in minutes. So the probes come first.

The logger still lands first, because it is small and because the history it collects cannot be recorded
afterwards. It runs in the background while the probes are built, so that battery health in M4 has months
of data to start from.

## Milestones

| Milestone | Scope | Field case it must pass | Status |
|---|---|---|---|
| M0 | Skeleton: modules, build, DI, navigation, CI, lint, docs | none | done |
| M1 | Battery logger: charge sessions into Room, CSV export, a charge-limit detector | FC-001 | next |
| M2 | Touch probe: a guided hold, flex and plug-in test, and a ghost-touch detector | FC-002 | |
| M3 | Camera probe and repair check: front and rear focus sharpness, dark frame, and a before-and-after comparison for a module swap | FC-003 | |
| M4 | Battery health: capacity and internal resistance with intervals, from the sessions M1 has logged | a battery case, written when the data exists | |
| M5 | Parts report and release: ranked verdicts with their evidence, links to parts and repair guides, F-Droid | all cases | |

### M1: battery logger

Done when the app has logged seven days of charge sessions on the test device without gaps. Each session that
stops at the same level, as in FC-001, is labelled "capped by a charge limit" and is not counted as evidence
against the USB-C port. The sampling approach is decided by measurement on the device and recorded as an ADR,
as `signals.md` already asks.

### M2: touch probe

The handling test in FC-002 is the protocol. The app asks the user to leave the phone flat, then to hold it,
then to flex it, then to plug in a charger, and finally to drag one finger over the whole screen. It records
every touch that the app's own window receives.

The detector in `core/estimation` flags a touch as a ghost when its duration and contact size are below those of
the user's own taps. It then tests whether the ghosts cluster on one sensor row or one sensor column, and whether
their rate rises with handling. Its test fixtures are synthetic traces with the shape of the FC-002 handling-test recording.
The raw recording stays in `analysis/data/raw/`, because typing can be read back from touch coordinates.

M2 has a positive case and a negative case. The detector must flag the FC-002 handling-test recording. The probe on the
replacement display must find no ghosts. A normal app sees touches through `MotionEvent`, not raw `getevent`
records, so the first M2 task checks on the device that a touch of 15 ms or less still reaches the app.

### M3: camera probe and repair check

FC-003 starts with a write-up in `field-cases.md`. The front camera has autofocus with a closest focus of 15 cm,
and it sits behind a hole in the display. A film or adhesive left over the hole after the swap is the first
suspect. The probe photographs a printed or on-screen target at two distances and reports a sharpness score for
each camera, plus a dark frame for hot pixels.

The repair check uses these probes before and after a module swap. It runs the probes for the swapped module and
for every module that the swap touched, and it compares the results with the module's earlier baseline. FC-003
is that case: the display swap cured the touch fault and may have affected the camera.

### M4: battery health

Capacity comes from coulomb counting over partial charges, and internal resistance comes from voltage steps at
load changes. Each estimate has a credible interval. The reference value is Android's learned capacity, read once
over adb and recorded in a field case. The milestone is done when the app's interval contains that value and is
narrower than 5% of the design capacity.

### M5: parts report and release

The report ranks the modules by probability of a fault and shows the signals and the field-case pattern behind
each one. Each module links to its spare part and its repair guide. The release goes to F-Droid, and a second
Fairphone (Gen. 6) owner runs the app for two weeks.

## Outside the horizon

These items stay in the design and wait for a field case that needs them:

- The audio loop, display colour screens and flash probes. No observed fault has involved these parts yet.
- The LiteRT anomaly model. A learned model needs months of data from more than one phone.
- The on-device language model that explains the report.
- Support for other phones. The parts map and the touch-sensor geometry are specific to the Fairphone (Gen. 6).

## How progress is measured

Each field case gets a unit test in `core/estimation`, named after the case, which runs that case's fixture
through the estimators and checks the expected verdict. The count of passing field-case tests out of all cases is
the progress figure. CI runs these tests, so the figure is always current.
