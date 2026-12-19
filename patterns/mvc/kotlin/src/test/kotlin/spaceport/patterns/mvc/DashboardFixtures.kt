package spaceport.patterns.mvc

fun anyShip() = aShip()

fun aShip(
    name: String = "any-ship",
    fuelPercent: Int = 60,
    priority: Int = 2,
) = ShipStatus(name = name, fuelPercent = fuelPercent, priority = priority)

fun aModel(vararg ships: ShipStatus) = FuelModel(ships.toList())
