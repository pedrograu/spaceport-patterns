package spaceport.patterns.mvc

class DashboardView(
    private val model: FuelModel,
    var controller: DashboardController,
    private val screen: (String) -> Unit,
    private vararg val panels: Panel,
) : Panel, FuelListener {

    fun refuelPressed(ship: String) = controller.refuel(ship)

    fun raisePriorityPressed(ship: String) = controller.raisePriority(ship)

    fun draw() = render(model.ships).forEach(screen)

    override fun modelChanged() = draw()

    override fun render(ships: List<ShipStatus>) = panels.flatMap { it.render(ships) }
}
