package spaceport.patterns.prototype

fun main() {
    val courierTemplate = Ship("Standard courier", crew = 2, listOf("chemical engine", "life support", "cargo bay 20 t"))
    val catalogue = ShipCatalogue()
    catalogue.register("standard courier", courierTemplate)
    catalogue.register("ore hauler", Ship("Ore hauler", crew = 4, listOf("ion engine", "life support", "cargo bay 300 t")))

    val swift = catalogue.create("standard courier")
    swift.name = "Swift"
    swift.addModule("deep-space comms")
    val spare = catalogue.create("standard courier")
    val oreMule = catalogue.create("ore hauler")
    oreMule.name = "Ore Mule"

    report("Courier 1", swift)
    report("Courier 2", spare)
    report("Template", courierTemplate)
    report("Hauler", oreMule)

    println("Ordering a heavy tug...")
    try {
        catalogue.create("heavy tug")
    } catch (rejection: IllegalArgumentException) {
        println("Rejected: ${rejection.message}")
    }
}

private fun report(label: String, ship: Ship) {
    println("%-9s -> %s (crew %d): %s".format(label, ship.name, ship.crew, ship.modules.joinToString(", ")))
}
