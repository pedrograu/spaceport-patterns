package spaceport.patterns.mvc

fun main() {
    val screen: (String) -> Unit = ::println
    val model = FuelModel(
        listOf(
            ShipStatus("Swift", fuelPercent = 40, priority = 1),
            ShipStatus("Ore Mule", fuelPercent = 35, priority = 2),
        )
    )
    val view = DashboardView(
        model,
        LiveController(model),
        screen,
        SummaryPanel(),
        ShipPanel("Swift"),
        ShipPanel("Ore Mule"),
    )

    model.subscribe(view)
    view.draw()

    screen("Operator refuels Swift.")
    view.refuelPressed("Swift")

    screen("Training mode: the operator refuels Ore Mule.")
    view.controller = TrainingController(model, screen)
    view.refuelPressed("Ore Mule")
}
