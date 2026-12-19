package spaceport.patterns.factorymethod

fun main() {
    val shipyards = listOf(MarsShipyard(), EuropaShipyard())

    shipyards.forEach { it.deliver() }
}
