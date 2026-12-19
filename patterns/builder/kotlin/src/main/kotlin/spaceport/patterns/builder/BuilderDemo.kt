package spaceport.patterns.builder

fun main() {
    val swift = Ship(
        name = "Swift",
        engine = Engine.CHEMICAL,
        cargoTonnes = 20,
        crew = 2,
        lifeSupport = true,
    )
    val lookout = Ship(name = "Lookout", comms = Comms.DEEP_SPACE)

    report(swift)
    report(lookout)

    println("Ordering Ore Mule with a crew of 4 and no life support...")
    try {
        Ship(name = "Ore Mule", cargoTonnes = 300, crew = 4)
    } catch (rejection: IllegalArgumentException) {
        println("Rejected: ${rejection.message}")
    }
}

private fun report(ship: Ship) {
    val lifeSupport = if (ship.lifeSupport) "life support" else "no life support"
    println(
        "%-8s %s engine, %d t cargo, crew %d, %s, %s comms"
            .format(ship.name, ship.engine.label, ship.cargoTonnes, ship.crew, lifeSupport, ship.comms.label)
    )
}
