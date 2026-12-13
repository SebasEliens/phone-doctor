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

## FC-002: phantom touches and a touch freeze after a drop

- **Part concerned:** DSP (display + touch panel).
- **Status:** likely explained (2026-12-13): a hardware fault in the touch layer of the display module or its
  connection, triggered by handling. The module has not been replaced yet, so the diagnosis is unconfirmed.

**Symptom.** After a fall on 2026-11-19, the on-screen keyboard sometimes types characters the user did not press, while
the user is typing (not when the phone lies untouched). Intermittent. On 2026-12-03 a sequence of ghost taps
occurred outside typing, after which the screen stopped responding to touch. By 2026-12-13 ghost taps were
frequent. The back cover is cracked at its lower-left corner (it is not recorded whether the user viewed it from
the front or the back) and the phone rocks slightly on a table; no bulge is visible.

**Competing explanations:**

1. Digitizer fault in the display module, caused by the impact: a phantom second contact or a mis-placed
   touch while a finger is on the glass, or a flaky region.
2. Keyboard app or input-method bug (software). Does not explain the 2026-12-03 episode.
3. Something on the glass: screen protector lifting, moisture, charger noise coupling into the panel. For the
   2026-12-03 episode the user reports no protector or moisture, and the phone was not on a charger.
4. Touch-controller lock-up from a firmware or driver bug, or triggered by a loose connector or drop damage.
   Fairphone (Gen. 6) owners report ghost touches and touch freezes on Android 16 without a drop, so a
   firmware cause was plausible before the 2026-12-13 test.
5. A swollen battery pressing on the back of the display. Android's learned capacity (4053 of 4300 mAh) and the
   discharge history show no wear, but swelling cannot be measured in software.

**Measurements** (raw events from the touch controller, `ESWIN EPH86XX Touchscreen`, 1116 × 2484 panel units, via `adb shell getevent`):

| Date | Test | Result |
|---|---|---|
| 2026-12-01 | 60 s untouched, screen on, on charger | 0 touch events (no ghost touches) |
| 2026-12-01 | Dead-zone trace: 15 finger strokes, mostly over the keyboard area, on charger | no position jumps (largest step 54 units, at a screen edge); reports every 4.2 ms (median); two pauses of 50-67 ms while the finger was down; one 34 ms lift at the left edge, where the finger left the glass |
| 2026-12-01 | Typed a pangram three times in a notes app (not recorded) | no phantom characters: the fault did not reproduce |

![Touch trace, 2026-12-01](img/fc-002-touch-trace-2026-12-01.png)

**Episode of 2026-12-03** (reconstructed from `logcat`, `dumpsys input` and `getevent`, local time):

| Time | Event |
|---|---|
| 12:37:32-12:37:40 | burst of touches in a third-party app; at 12:37:38.1-12:37:39.1 the system logged 8 changes of touch target (`input_interaction`) in under 1 s |
| 12:37:40 | last raw touch event; the panel then goes silent |
| 12:38:08 | charger connected, so the burst and the start of the freeze happened on battery |
| 12:41:23 | screen off for about 0.5 s; no touchscreen disable/enable logged; touch stays dead |
| 12:42 | 20 s and 15 s raw recordings: 0 touch events (whether the user was swiping is not confirmed); the rest of the system responds |
| 12:43:38 | screen off for about 1.4 s; Android disables and re-enables the touchscreen |
| 12:43:41 | touch works again, after about 6 minutes and without a reboot |
| 12:44:03-12:44:33 | 30 s raw recording, user asked to leave the phone untouched: 0 touch events |

Limits: the burst itself was not recorded as raw events, so there are no coordinates, and the user's own touches
cannot be separated from phantom ones. `input_interaction` logs a change of target window, not every touch. The
kernel log is not readable over adb on this build, so driver errors would not be visible.

**Reading of the episode.** Recovery after the touchscreen was disabled and re-enabled suggests a locked-up
controller that a reset cleared, rather than a permanently dead panel. It does not say what caused the lock-up.
The display module stays the first suspect because the trouble began after the drop. Next: if it recurs, record
raw events during the burst, and note the time and whether the phone had just been bumped or twisted.

**Test of 2026-12-13** (raw events recorded on the phone so the cable could be unplugged; the user tapped three
times in the top-left corner between steps; ghost taps were already occurring when the test began). A ghost is
a touch lasting 15 ms or less; the user's own marker taps lasted 50-80 ms and had a larger contact size.

| Step | Ghost touches | Rate |
|---|---|---|
| Before the test: cable in, handling not recorded (2 min) | 28 | 13/min |
| A. Flat on a table, unplugged, untouched (47 s) | 1 | 1/min |
| B. Held by the edges, glass untouched (47 s) | 21 | 27/min |
| C. Frame gently flexed and twisted (29 s) | 13 | 27/min |
| D. Wall charger plugged in, then flat (25 s) | 28, all within 10 s of plugging in | 67/min |
| E. One finger dragged over the whole screen (26 s) | 0 | 0 |

![Ghost touches, 2026-12-13](img/fc-002-ghost-touches-2026-12-13.png)

- **Location:** 64 of the 91 ghosts (70%) lie on one row, y 2150-2210 (88% of the way down the screen), across
  its full width; that is the bottom row of the on-screen keyboard. 81 of 91 (89%) lie on that row or on a
  column at x 330-370. A touch sensor is a grid of row and column electrodes, so this fits one damaged row and
  one damaged column.
- **Speed:** 10 ghosts slid 200-1115 units within 15 ms, far faster than a finger.
- **Finger drag:** 4839 reports, median interval 4.2 ms, largest step 162 units, no dead zones, no lift during
  26 s. There were 17 pauses of 50-130 ms between reports while the finger was down, similar to the 2026-12-01
  trace.

**Reading of the 2026-12-13 test.** Ghosts appear when the phone is held, flexed or has a plug inserted, and
almost never when it lies still; they lie on sensor lines and last a few milliseconds. That points to a
mechanical fault in the touch layer of the display module or its connection, not to firmware, which would not
follow handling or sensor lines. Charger noise cannot be separated from the handling of plugging in. Software
cannot tell a damaged panel from a damaged connector, nor whether a swollen battery is adding pressure.
Recommended repair: display module and back cover, with a check of the battery while the phone is open. If the
ghosts persist after the replacement, this reading is wrong.

**Reading of the 2026-12-01 tests.** In this sample the panel tracks smoothly with no dead zones, jumps or phantom touches, and
the second test shows the recording does capture real touches, so the silent minute in the first test is a
genuine negative. Because the fault is intermittent this does not clear the display module. No second contact
(`ABS_MT_SLOT` events) appeared in the trace. Since the fault shows up while typing, the next test records raw
events during real typing and looks for extra touch-downs: very short or light taps, or a second contact while
a finger is down. Also: repeat the tests when the random typing happens, and note whether it happens on the charger, off it, or both (charger
noise is a known cause of phantom touches).

**Why it matters for phone-doctor.** This is the target case for the M3 touch-grid probe. Note that a normal app
cannot read raw input events; the in-app probe sees touches through the UI toolkit, so it measures what the
keyboard would see. The probe should report coverage gaps, position jumps and touches that arrive with no
finger down, each with a location on screen. The 2026-12-03 episode adds a candidate pattern: a burst of touches,
then silence until the screen is turned off and on. The 2026-12-13 test adds the strongest signs so far: very
short touches lying on one row or column of the sensor, and a ghost rate that rises when the phone is handled.
The probe can ask the user to hold, flex and plug in the phone in turn, as in that test. Silence alone is not evidence, since an untouched phone
is silent too; the probe has to ask the user to touch the screen.

**Expected verdict:** if ghost touches or dead zones are found, the display module ranks first with a probability
reflecting how often they recur; if not, the app should say the hardware looks fine and point at software.
