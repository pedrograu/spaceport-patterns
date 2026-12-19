package spaceport.patterns.state

fun anyShip() = aShip()

fun aShip(name: String = "any-ship") = Ship(name)
