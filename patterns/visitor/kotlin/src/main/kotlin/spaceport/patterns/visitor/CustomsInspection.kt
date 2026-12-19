package spaceport.patterns.visitor

fun customsInspection(cargo: Cargo): String = when (cargo) {
    is BulkCargo -> "cleared"
    is HazardousCargo -> if (cargo.permitOnBoard) "cleared" else "held (no hazard permit)"
    is PerishableCargo -> if (cargo.temperatureLogged) "cleared" else "held (no temperature log)"
}
