package spaceport.patterns.composite

fun anyModule() = aModule()

fun aModule(name: String = "any-module", massTonnes: Int = 100) = ShipModule(name, massTonnes)
