import pytest

from mvc.fuel_model import FuelModel, ShipStatus


def _a_ship(name: str = "any-ship", fuel_percent: int = 60, priority: int = 2) -> ShipStatus:
    return ShipStatus(name, fuel_percent, priority)


@pytest.fixture
def a_ship():
    return _a_ship


@pytest.fixture
def any_ship() -> ShipStatus:
    return _a_ship()


@pytest.fixture
def a_model():
    return lambda *ships: FuelModel(list(ships))
