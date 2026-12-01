# core/sensing

Android signal collectors. Everything here touches platform APIs, so:

- Verify each API on developer.android.com before use: units, sign conventions, min API level, permission.
  Comment the API level when it is above minSdk 31, e.g. `// API 34+: EXTRA_CYCLE_COUNT`.
- Record raw values in the units Android reports (µA, µAh, mV, 0.1 °C) using the `core/model` value classes.
- Some values are device-dependent (e.g. the sign of `BATTERY_PROPERTY_CURRENT_NOW`, or whether it is an
  instantaneous or averaged value). Detect or calibrate per device; never assume.
- Every new or changed collector updates `docs/signals.md` in the same PR.
- No signal may require READ_LOGS/DUMP ("power mode"); such signals are optional extras behind a capability check.
