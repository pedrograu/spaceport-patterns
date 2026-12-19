from mvc.controllers import LiveController, TrainingController
from mvc.dashboard_view import DashboardView
from mvc.fuel_model import FuelModel, ShipStatus
from mvc.panels import ShipPanel, SummaryPanel


def main() -> None:
    model = FuelModel([
        ShipStatus("Swift", fuel_percent=40, priority=1),
        ShipStatus("Ore Mule", fuel_percent=35, priority=2),
    ])
    view = DashboardView(
        model, LiveController(model), print, SummaryPanel(), ShipPanel("Swift"), ShipPanel("Ore Mule")
    )

    model.subscribe(view.draw)
    view.draw()

    print("Operator refuels Swift.")
    view.refuel_pressed("Swift")

    print("Training mode: the operator refuels Ore Mule.")
    view.controller = TrainingController(model, print)
    view.refuel_pressed("Ore Mule")


if __name__ == "__main__":
    main()
