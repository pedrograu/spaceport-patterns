package spaceport.patterns.adapter

class ShipComputer(
    private val ship: String,
    private val fuelPercent: Int,
    private val hullKelvin: Int,
) : TelemetrySource {

    override fun reading() = TelemetryReading(ship, fuelPercent, hullKelvin)
}
