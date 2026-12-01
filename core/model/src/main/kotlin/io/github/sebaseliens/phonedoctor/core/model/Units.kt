package io.github.sebaseliens.phonedoctor.core.model

// Physical quantities as zero-cost value classes, in the integer units Android reports them in.
// Convert to SI doubles only inside estimators. See AGENTS.md, "Units".

/** Instantaneous current. BatteryManager.BATTERY_PROPERTY_CURRENT_NOW reports µA; sign convention varies by device. */
@JvmInline
value class MicroAmps(
    val value: Long,
) {
    fun toAmps(): Double = value / MICRO
}

/** Battery charge. BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER reports µAh. */
@JvmInline
value class MicroAmpHours(
    val value: Long,
) {
    fun toMilliAmpHours(): Double = value / MILLI_PER_MICRO
}

/** Battery voltage. Intent extra BatteryManager.EXTRA_VOLTAGE reports mV. */
@JvmInline
value class MilliVolts(
    val value: Int,
) {
    fun toVolts(): Double = value / MILLI
}

/** Temperature. Intent extra BatteryManager.EXTRA_TEMPERATURE reports tenths of a degree Celsius. */
@JvmInline
value class DeciCelsius(
    val value: Int,
) {
    fun toCelsius(): Double = value / DECI
}

private const val MICRO = 1_000_000.0
private const val MILLI = 1_000.0
private const val MILLI_PER_MICRO = 1_000.0
private const val DECI = 10.0
