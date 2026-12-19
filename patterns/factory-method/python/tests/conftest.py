from dataclasses import dataclass
from typing import Callable

import pytest

from factory_method.ship import Ship
from factory_method.shipyard import Shipyard


@dataclass(frozen=True)
class _TestShip:
    name: str
    feature: str


def _a_ship(name: str = "any-ship", feature: str = "any-feature") -> Ship:
    return _TestShip(name, feature)


def _a_shipyard(
    name: str = "any-shipyard",
    ship: Ship | None = None,
    log: Callable[[str], None] = lambda step: None,
) -> Shipyard:
    shipyard_name = name
    built = ship if ship is not None else _a_ship()

    class _TestShipyard(Shipyard):
        name = shipyard_name

        def build_ship(self) -> Ship:
            return built

    return _TestShipyard(log)


@pytest.fixture
def a_ship():
    return _a_ship


@pytest.fixture
def any_ship() -> Ship:
    return _a_ship()


@pytest.fixture
def a_shipyard():
    return _a_shipyard
