package spaceport.patterns.observer

fun anyReading() = aReading()

fun aReading(
    ship: String = "any-ship",
    fuelPercent: Int = 50,
    hullKelvin: Int = 500,
) = TelemetryReading(ship = ship, fuelPercent = fuelPercent, hullKelvin = hullKelvin)
