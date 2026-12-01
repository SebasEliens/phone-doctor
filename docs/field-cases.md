# Field cases

Real faults observed on a real device, kept as validation targets for phone-doctor. Each case records the symptom,
what was measured, the competing explanations, and what the app should eventually conclude. No personal data:
device model and OS build only.

Device for all cases below: Fairphone (Gen. 6), Android 16 (API 36), build `FP6.QREL.16.111.0`.

---

## FC-001: plugged in, not charging, stuck at 80%

- **Part concerned:** none (charge-limit setting); confounder for BAT and USB.
- **Status:** explained. The battery-protection setting (80% charge limit) was on.

**Observation (2026-12-01, via adb):**

| Source | Value | Meaning |
|---|---|---|
| `dumpsys battery` | `AC powered: true`, `level: 80`, `status: 3` | plugged in, 80%, `BATTERY_STATUS_DISCHARGING` |
| system property | `persist.sys.battery.protect.enable = 1` | the charge limit is enabled |

**Why it matters for phone-doctor.** "Plugged in but not charging" also describes a worn USB-C port or a bad
cable. A detector that treats every interrupted charge as a connector fault would blame the wrong module here.
The system property is not readable by a normal app, so the app has to tell the cases apart from the charge
curve itself:

- a charge limit stops at the **same level** every time (here 80%) and the stop is clean;
- a connector fault interrupts at **varying levels**, often with `EXTRA_PLUGGED` flickering and current dropping to zero mid-charge.

**Expected verdict:** charge sessions are flagged as "capped by a charge limit", not counted as connector
evidence, and capacity estimation uses the partial charges (which coulomb counting handles anyway).

---

## FC-002: phantom keyboard input after a drop

- **Part concerned:** DSP (display + touch panel), if hardware.
- **Status:** under investigation.

**Symptom.** After a fall, the on-screen keyboard sometimes types characters the user did not press, while
the user is typing (not when the phone lies untouched). Intermittent.

**Competing explanations:**

1. Digitizer fault in the display module, caused by the impact: a phantom second contact or a mis-placed
   touch while a finger is on the glass, or a flaky region.
2. Keyboard app or input-method bug (software).
3. Something on the glass: screen protector lifting, moisture, charger noise coupling into the panel.

**Measurements** (raw events from the touch controller, `ESWIN EPH86XX Touchscreen`, 1116 × 2484 panel units, via `adb shell getevent`):

| Date | Test | Result |
|---|---|---|
| 2026-12-01 | 60 s untouched, screen on, on charger | 0 touch events (no ghost touches) |
| 2026-12-01 | Dead-zone trace: 15 finger strokes, mostly over the keyboard area, on charger | no position jumps (largest step 54 units, at a screen edge); reports every 4.2 ms (median); two pauses of 50-67 ms while the finger was down; one 34 ms lift at the left edge, where the finger left the glass |
| 2026-12-01 | Typed a pangram three times in a notes app (not recorded) | no phantom characters: the fault did not reproduce |

![Touch trace, 2026-12-01](img/fc-002-touch-trace-2026-12-01.png)

**Reading so far.** In this sample the panel tracks smoothly with no dead zones, jumps or phantom touches, and
the second test shows the recording does capture real touches, so the silent minute in the first test is a
genuine negative. Because the fault is intermittent this does not clear the display module. No second contact
(`ABS_MT_SLOT` events) appeared in the trace. Since the fault shows up while typing, the next test records raw
events during real typing and looks for extra touch-downs: very short or light taps, or a second contact while
a finger is down. Also: repeat the tests when the random typing happens, and note whether it happens on the charger, off it, or both (charger
noise is a known cause of phantom touches).

**Why it matters for phone-doctor.** This is the target case for the M3 touch-grid probe. Note that a normal app
cannot read raw input events; the in-app probe sees touches through the UI toolkit, so it measures what the
keyboard would see. The probe should report coverage gaps, position jumps and touches that arrive with no
finger down, each with a location on screen.

**Expected verdict:** if ghost touches or dead zones are found, the display module ranks first with a probability
reflecting how often they recur; if not, the app should say the hardware looks fine and point at software.
