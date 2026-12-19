package spaceport.patterns.abstractfactory

fun main() {
    val marsHauler = ShipAssembly(MarsModules).buildHauler()
    val europaHauler = ShipAssembly(EuropaModules).buildHauler()

    report("Mars hauler", marsHauler)
    report("Europa hauler", europaHauler)
}

private fun report(name: String, hauler: Hauler) {
    println(name)
    println("  Engine:       ${hauler.engine.description}")
    println("  Life support: ${hauler.lifeSupport.description}")
    println("  Comms:        ${hauler.comms.description}")
}
