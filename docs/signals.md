# Signal inventory

Every signal the app reads, where it comes from, what it costs, and which part it informs.
**Update this file in the same PR that adds or changes a collector.**

Status: `planned` = not implemented, API details still to be verified against developer.android.com and on the
Fairphone (Gen. 6); `verified` = API checked; `live` = collected in the app.

Parts: BAT battery · DSP display · USB USB-C port + loudspeaker · CAM cameras + earpiece · TOP top unit (flash, ToF).

## Passive signals

| Signal | API | Unit | Min API | Permission | Sampling | Informs | Status |
|---|---|---|---|---|---|---|---|
| Battery current | `BatteryManager.getIntProperty(BATTERY_PROPERTY_CURRENT_NOW)` | µA (sign device-dependent) | 21 | none | high-rate while charging (approach: ADR in M1) | BAT | planned |
| Charge counter | `BatteryManager.getIntProperty(BATTERY_PROPERTY_CHARGE_COUNTER)` | µAh | 21 | none | with current | BAT | planned |
| Battery voltage | `ACTION_BATTERY_CHANGED` extra `EXTRA_VOLTAGE` | mV | 1 | none | with current | BAT | planned |
| Battery temperature | `ACTION_BATTERY_CHANGED` extra `EXTRA_TEMPERATURE` | 0.1 °C | 1 | none | with current | BAT | planned |
| Charging status / plug type | `EXTRA_STATUS`, `EXTRA_PLUGGED` | enum | 1 | none | on change | BAT, USB | planned |
| Cycle count | `EXTRA_CYCLE_COUNT` | count | 34 | none | daily | BAT | planned |
| Thermal status | `PowerManager.getCurrentThermalStatus()` / listener | enum | 29 | none | on change | BAT, (system) | planned |
| Thermal headroom | `PowerManager.getThermalHeadroom(forecastSeconds)` | ratio | 30 | none | periodic | BAT | planned |
| Motion / environment sensors | `SensorManager` | per sensor | — | none (high rates need `HIGH_SAMPLING_RATE_SENSORS`) | probes only | TOP, CAM | planned |
| Cellular signal strength | `TelephonyManager` / `SignalStrength` | dBm | — | to verify | periodic | (antenna, not modular) | planned |
| Wi-Fi RSSI | `ConnectivityManager` network callbacks / `WifiInfo` | dBm | — | to verify (may need location) | periodic | (antenna, not modular) | planned |

## Probe signals (M2 touch, M3 camera; the rest after the horizon)

| Probe | API | Permission | Informs | Status |
|---|---|---|---|---|
| Swept-sine audio loop | `AudioTrack` → `AudioRecord` | `RECORD_AUDIO` (runtime) | USB (loudspeaker), CAM (earpiece), mics | planned |
| Touch grid | Compose pointer input | none | DSP | planned |
| Display colour screens | full-screen colour fields, user-reported | none | DSP | planned |
| Camera dark / flat frame | CameraX or Camera2 | `CAMERA` (runtime) | CAM | planned |
| Flash | `CameraManager.setTorchMode` | none for torch | TOP | planned |

## Not available to a normal app

| Signal | Why | Possible route |
|---|---|---|
| True battery state of health | System API / privileged permission | none; estimate it ourselves (M4) |
| logcat, `dumpsys battery` / `batterystats` | `READ_LOGS` / `DUMP` are signature/privileged | optional "power mode": user grants via `adb shell pm grant`; never required |

## Merged-manifest permissions (M0)

`WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE` are merged in by WorkManager.
`ACCESS_NETWORK_STATE` only lets WorkManager evaluate network constraints; it grants no network access.
`INTERNET` is explicitly removed.

## Open questions

- Which sampling approach captures complete charge sessions on the Fairphone (Gen. 6) under Android 15 background
  limits (e.g. a user-started foreground service while charging vs. WorkManager at its 15-minute floor)?
  To be measured on-device and recorded as an ADR in M1.
- Sign convention and averaging window of `BATTERY_PROPERTY_CURRENT_NOW` on this device.
