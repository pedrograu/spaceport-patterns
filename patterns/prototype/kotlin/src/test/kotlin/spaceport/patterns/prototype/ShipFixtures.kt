package spaceport.patterns.prototype

fun anyShip() = aShip()

fun aShip(
    name: String = "any-ship",
    crew: Int = 2,
    modules: List<String> = listOf("chemical engine", "life support"),
) = Ship(name, crew, modules)
