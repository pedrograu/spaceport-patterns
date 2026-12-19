from dataclasses import dataclass, replace
from typing import Callable

FuelListener = Callable[[], None]


@dataclass(frozen=True)
class ShipStatus:
    name: str
    fuel_percent: int
    priority: int

    def __post_init__(self) -> None:
        if not 0 <= self.fuel_percent <= 100:
            raise ValueError(f"Fuel must be between 0 and 100%: {self.fuel_percent}%")
        if self.priority < 1:
            raise ValueError(f"Priority must be at least 1: {self.priority}")


class FuelModel:
    def __init__(self, ships: list[ShipStatus]) -> None:
        self._ships: dict[str, ShipStatus] = {}
        self._listeners: list[FuelListener] = []
        for ship in ships:
            if ship.name in self._ships:
                raise ValueError(f"Ship tracked twice: {ship.name}")
            self._ships[ship.name] = ship

    def subscribe(self, listener: FuelListener) -> None:
        self._listeners.append(listener)

    @property
    def ships(self) -> list[ShipStatus]:
        return list(self._ships.values())

    def ship(self, name: str) -> ShipStatus:
        if name not in self._ships:
            raise ValueError(f"Unknown ship: {name}")
        return self._ships[name]

    def refuel(self, name: str) -> None:
        self._update(replace(self.ship(name), fuel_percent=100))

    def raise_priority(self, name: str) -> None:
        ship = self.ship(name)
        if ship.priority == 1:
            raise ValueError(f"{name} already has priority 1")
        self._update(replace(ship, priority=ship.priority - 1))

    def _update(self, ship: ShipStatus) -> None:
        self._ships[ship.name] = ship
        for listener in list(self._listeners):
            listener()
