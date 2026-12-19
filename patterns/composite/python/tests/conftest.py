import pytest

from composite.fleet_part import ShipModule


def _a_module(name: str = "any-module", mass_tonnes: int = 100) -> ShipModule:
    return ShipModule(name, mass_tonnes)


@pytest.fixture
def a_module():
    return _a_module


@pytest.fixture
def any_module() -> ShipModule:
    return _a_module()
