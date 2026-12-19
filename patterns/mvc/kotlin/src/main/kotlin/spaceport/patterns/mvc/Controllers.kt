package spaceport.patterns.mvc

interface DashboardController {
    fun refuel(ship: String)
    fun raisePriority(ship: String)
}

class LiveController(private val model: FuelModel) : DashboardController {

    override fun refuel(ship: String) = model.refuel(ship)

    override fun raisePriority(ship: String) = model.raisePriority(ship)
}

class TrainingController(private val model: FuelModel, private val log: (String) -> Unit) : DashboardController {

    override fun refuel(ship: String) =
        log("training: would refuel $ship from ${model.ship(ship).fuelPercent}%")

    override fun raisePriority(ship: String) =
        log("training: would raise the priority of $ship from ${model.ship(ship).priority}")
}
