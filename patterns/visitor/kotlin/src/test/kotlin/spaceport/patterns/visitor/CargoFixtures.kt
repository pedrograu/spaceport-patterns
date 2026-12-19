package spaceport.patterns.visitor

fun anyBulkCargo() = aBulkCargo()

fun anyHazardousCargo() = aHazardousCargo()

fun anyPerishableCargo() = aPerishableCargo()

fun aBulkCargo(name: String = "any-bulk-cargo", weightTonnes: Int = 100) =
    BulkCargo(name = name, weightTonnes = weightTonnes)

fun aHazardousCargo(
    name: String = "any-hazardous-cargo",
    weightTonnes: Int = 10,
    hazardClass: Int = 1,
    permitOnBoard: Boolean = true,
) = HazardousCargo(name = name, weightTonnes = weightTonnes, hazardClass = hazardClass, permitOnBoard = permitOnBoard)

fun aPerishableCargo(
    name: String = "any-perishable-cargo",
    weightTonnes: Int = 10,
    temperatureLogged: Boolean = true,
) = PerishableCargo(name = name, weightTonnes = weightTonnes, temperatureLogged = temperatureLogged)
