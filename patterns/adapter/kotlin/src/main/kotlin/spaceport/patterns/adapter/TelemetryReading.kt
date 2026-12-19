package spaceport.patterns.adapter

data class TelemetryReading(
    val ship: String,
    val fuelPercent: Int,
    val hullKelvin: Int,
)
