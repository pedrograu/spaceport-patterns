package spaceport.patterns.observer

data class TelemetryReading(
    val ship: String,
    val fuelPercent: Int,
    val hullKelvin: Int,
)
