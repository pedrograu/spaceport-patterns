from typing import Callable, Protocol

from mvc.fuel_model import FuelModel


class DashboardController(Protocol):
    def refuel(self, ship: str) -> None: ...

    def raise_priority(self, ship: str) -> None: ...


class LiveController:
    def __init__(self, model: FuelModel) -> None:
        self.model = model

    def refuel(self, ship: str) -> None:
        self.model.refuel(ship)

    def raise_priority(self, ship: str) -> None:
        self.model.raise_priority(ship)


class TrainingController:
    def __init__(self, model: FuelModel, log: Callable[[str], None]) -> None:
        self.model = model
        self.log = log

    def refuel(self, ship: str) -> None:
        self.log(f"training: would refuel {ship} from {self.model.ship(ship).fuel_percent}%")

    def raise_priority(self, ship: str) -> None:
        self.log(f"training: would raise the priority of {ship} from {self.model.ship(ship).priority}")
