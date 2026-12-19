package spaceport.patterns.mvc

data class ShipStatus(val name: String, val fuelPercent: Int, val priority: Int) {

    init {
        require(fuelPercent in 0..100) { "Fuel must be between 0 and 100%: $fuelPercent%" }
        require(priority >= 1) { "Priority must be at least 1: $priority" }
    }
}

fun interface FuelListener {
    fun modelChanged()
}

class FuelModel(ships: List<ShipStatus>) {

    private val statuses = linkedMapOf<String, ShipStatus>()
    private val listeners = mutableListOf<FuelListener>()

    init {
        ships.forEach { require(statuses.putIfAbsent(it.name, it) == null) { "Ship tracked twice: ${it.name}" } }
    }

    val ships: List<ShipStatus> get() = statuses.values.toList()

    fun subscribe(listener: FuelListener) {
        listeners += listener
    }

    fun ship(name: String): ShipStatus = requireNotNull(statuses[name]) { "Unknown ship: $name" }

    fun refuel(name: String) = update(ship(name).copy(fuelPercent = 100))

    fun raisePriority(name: String) {
        val ship = ship(name)
        require(ship.priority > 1) { "$name already has priority 1" }
        update(ship.copy(priority = ship.priority - 1))
    }

    private fun update(ship: ShipStatus) {
        statuses[ship.name] = ship
        listeners.toList().forEach { it.modelChanged() }
    }
}
