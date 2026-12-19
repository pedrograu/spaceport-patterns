package spaceport.patterns.factorymethod

abstract class Shipyard(private val name: String, private val log: (String) -> Unit) {

    fun deliver(): Ship {
        val ship = buildShip()
        log("$name: assembling ${ship.name}")
        log("$name: testing ${ship.name}, ${ship.feature}")
        log("$name: ${ship.name} fuelled and delivered")
        return ship
    }

    protected abstract fun buildShip(): Ship
}

class MarsShipyard(log: (String) -> Unit = ::println) : Shipyard("Mars shipyard", log) {
    override fun buildShip() = DustRunner()
}

class EuropaShipyard(log: (String) -> Unit = ::println) : Shipyard("Europa shipyard", log) {
    override fun buildShip() = IceBreaker()
}
