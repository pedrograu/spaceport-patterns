from abc import ABC, abstractmethod
from typing import Callable

from factory_method.ship import DustRunner, IceBreaker, Ship


class Shipyard(ABC):
    name: str

    def __init__(self, log: Callable[[str], None] = print) -> None:
        self.log = log

    def deliver(self) -> Ship:
        ship = self.build_ship()
        self.log(f"{self.name}: assembling {ship.name}")
        self.log(f"{self.name}: testing {ship.name}, {ship.feature}")
        self.log(f"{self.name}: {ship.name} fuelled and delivered")
        return ship

    @abstractmethod
    def build_ship(self) -> Ship: ...


class MarsShipyard(Shipyard):
    name = "Mars shipyard"

    def build_ship(self) -> Ship:
        return DustRunner()


class EuropaShipyard(Shipyard):
    name = "Europa shipyard"

    def build_ship(self) -> Ship:
        return IceBreaker()
