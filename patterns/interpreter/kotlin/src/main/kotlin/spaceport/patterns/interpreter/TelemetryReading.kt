package spaceport.patterns.interpreter

data class TelemetryReading(
    val ship: String,
    val fuelPercent: Int,
    val hullKelvin: Int,
)
