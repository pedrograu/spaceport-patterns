import pytest

from state.ship import Ship


def _a_ship(name: str = "any-ship") -> Ship:
    return Ship(name)


@pytest.fixture
def a_ship():
    return _a_ship


@pytest.fixture
def any_ship() -> Ship:
    return _a_ship()
