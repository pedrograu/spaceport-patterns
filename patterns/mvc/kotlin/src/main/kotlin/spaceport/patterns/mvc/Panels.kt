package spaceport.patterns.mvc

fun interface Panel {
    fun render(ships: List<ShipStatus>): List<String>
}

class ShipPanel(private val ship: String) : Panel {

    override fun render(ships: List<ShipStatus>): List<String> {
        val status = requireNotNull(ships.find { it.name == ship }) { "Unknown ship: $ship" }
        return listOf("%-9s| %3d%% fuel | priority %d".format(status.name, status.fuelPercent, status.priority))
    }
}

class SummaryPanel : Panel {

    override fun render(ships: List<ShipStatus>) =
        listOf("Fuel dashboard | low on fuel: ${ships.count { it.fuelPercent < LOW_FUEL_PERCENT }} of ${ships.size}")

    private companion object {
        const val LOW_FUEL_PERCENT = 50
    }
}
