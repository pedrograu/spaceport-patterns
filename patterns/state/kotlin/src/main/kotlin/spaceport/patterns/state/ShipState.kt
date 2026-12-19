package spaceport.patterns.state

sealed interface ShipState {
    val status: String

    fun launch(ship: Ship): ShipState = cannot(ship, "launch")
    fun reachOrbit(ship: Ship): ShipState = cannot(ship, "reach orbit")
    fun beginLanding(ship: Ship): ShipState = cannot(ship, "begin landing")
    fun touchDown(ship: Ship): ShipState = cannot(ship, "touch down")

    private fun cannot(ship: Ship, action: String): Nothing =
        error("${ship.name} cannot $action: it is $status")
}

object Docked : ShipState {
    override val status = "docked"
    override fun launch(ship: Ship) = Launching
}

object Launching : ShipState {
    override val status = "launching"
    override fun reachOrbit(ship: Ship) = InOrbit
}

object InOrbit : ShipState {
    override val status = "in orbit"
    override fun beginLanding(ship: Ship) = Landing
}

object Landing : ShipState {
    override val status = "landing"
    override fun touchDown(ship: Ship) = Docked
}
