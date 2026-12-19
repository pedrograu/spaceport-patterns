from typing import Protocol

from mvc.fuel_model import ShipStatus

LOW_FUEL_PERCENT = 50


class Panel(Protocol):
    def render(self, ships: list[ShipStatus]) -> list[str]: ...


class ShipPanel:
    def __init__(self, ship: str) -> None:
        self.ship = ship

    def render(self, ships: list[ShipStatus]) -> list[str]:
        status = next((s for s in ships if s.name == self.ship), None)
        if status is None:
            raise ValueError(f"Unknown ship: {self.ship}")
        return [f"{status.name:<9}| {status.fuel_percent:>3}% fuel | priority {status.priority}"]


class SummaryPanel:
    def render(self, ships: list[ShipStatus]) -> list[str]:
        low = sum(1 for s in ships if s.fuel_percent < LOW_FUEL_PERCENT)
        return [f"Fuel dashboard | low on fuel: {low} of {len(ships)}"]
