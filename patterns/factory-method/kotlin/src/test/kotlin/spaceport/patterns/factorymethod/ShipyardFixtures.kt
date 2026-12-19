package spaceport.patterns.factorymethod

fun anyShip() = aShip()

fun aShip(name: String = "any-ship", feature: String = "any-feature") = object : Ship {
    override val name = name
    override val feature = feature
}

fun aShipyard(name: String = "any-shipyard", ship: Ship = anyShip(), log: (String) -> Unit = {}) =
    object : Shipyard(name, log) {
        override fun buildShip() = ship
    }
