package spaceport.patterns.composite

abstract class Group(override val name: String, private val parts: List<FleetPart>) : FleetPart {

    override val massTonnes get() = parts.sumOf { it.massTonnes }

    override fun describe() = listOf(summary()) + parts.flatMap { part -> part.describe().map { "  $it" } }
}

class Ship(name: String, vararg modules: ShipModule) : Group(name, modules.toList())

class Squadron(name: String, vararg parts: FleetPart) : Group(name, parts.toList())
