package spaceport.patterns.observer

fun interface TelemetryListener {
    fun onReading(reading: TelemetryReading)
}

class FuelGauge(private val screen: (String) -> Unit) : TelemetryListener {

    override fun onReading(reading: TelemetryReading) =
        screen("Fuel gauge  | ${reading.ship}: ${reading.fuelPercent}% fuel")
}

class HullTemperatureAlarm(private val thresholdKelvin: Int, private val screen: (String) -> Unit) : TelemetryListener {

    override fun onReading(reading: TelemetryReading) {
        if (reading.hullKelvin > thresholdKelvin) {
            screen("Hull alarm  | ${reading.ship}: hull at ${reading.hullKelvin} K, above $thresholdKelvin K!")
        }
    }
}

class MissionLog(private val screen: (String) -> Unit) : TelemetryListener {

    override fun onReading(reading: TelemetryReading) =
        screen("Mission log | ${reading.ship}: fuel ${reading.fuelPercent}%, hull ${reading.hullKelvin} K")
}
