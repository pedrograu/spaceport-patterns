from __future__ import annotations

from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from state.ship import Ship


class InvalidAction(Exception):
    pass


class ShipState:
    status: str

    def launch(self, ship: Ship) -> ShipState:
        raise self._cannot(ship, "launch")

    def reach_orbit(self, ship: Ship) -> ShipState:
        raise self._cannot(ship, "reach orbit")

    def begin_landing(self, ship: Ship) -> ShipState:
        raise self._cannot(ship, "begin landing")

    def touch_down(self, ship: Ship) -> ShipState:
        raise self._cannot(ship, "touch down")

    def _cannot(self, ship: Ship, action: str) -> InvalidAction:
        return InvalidAction(f"{ship.name} cannot {action}: it is {self.status}")


class Docked(ShipState):
    status = "docked"

    def launch(self, ship: Ship) -> ShipState:
        return Launching()


class Launching(ShipState):
    status = "launching"

    def reach_orbit(self, ship: Ship) -> ShipState:
        return InOrbit()


class InOrbit(ShipState):
    status = "in orbit"

    def begin_landing(self, ship: Ship) -> ShipState:
        return Landing()


class Landing(ShipState):
    status = "landing"

    def touch_down(self, ship: Ship) -> ShipState:
        return Docked()
