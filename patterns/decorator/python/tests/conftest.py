import pytest

from decorator.cargo import BasicShipment, Cargo


class _FixedCargo:
    def __init__(self, description: str, price: int) -> None:
        self._description = description
        self._price = price

    def price(self) -> int:
        return self._price

    def description(self) -> str:
        return self._description


def _a_cargo(description: str = "any-cargo", price: int = 1000) -> Cargo:
    return _FixedCargo(description, price)


@pytest.fixture
def a_cargo():
    return _a_cargo


@pytest.fixture
def any_cargo() -> Cargo:
    return _a_cargo()


@pytest.fixture
def a_basic_shipment():
    return BasicShipment
