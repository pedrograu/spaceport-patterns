package spaceport.patterns.decorator

fun anyCargo() = aCargo()

fun aCargo(description: String = "any-cargo", price: Int = 1000): Cargo = object : Cargo {
    override fun price() = price
    override fun description() = description
}

fun aBasicShipment(weightTonnes: Int) = BasicShipment(weightTonnes)
