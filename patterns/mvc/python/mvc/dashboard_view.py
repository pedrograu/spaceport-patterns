from typing import Callable

from mvc.controllers import DashboardController
from mvc.fuel_model import FuelModel, ShipStatus
from mvc.panels import Panel


class DashboardView:
    def __init__(
        self,
        model: FuelModel,
        controller: DashboardController,
        screen: Callable[[str], None],
        *panels: Panel,
    ) -> None:
        self.model = model
        self.controller = controller
        self.screen = screen
        self._panels = list(panels)

    def refuel_pressed(self, ship: str) -> None:
        self.controller.refuel(ship)

    def raise_priority_pressed(self, ship: str) -> None:
        self.controller.raise_priority(ship)

    def draw(self) -> None:
        for line in self.render(self.model.ships):
            self.screen(line)

    def render(self, ships: list[ShipStatus]) -> list[str]:
        return [line for panel in self._panels for line in panel.render(ships)]
