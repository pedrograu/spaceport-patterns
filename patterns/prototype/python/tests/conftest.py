import pytest

from prototype.ship import Ship


def _a_ship(
    name: str = "any-ship",
    crew: int = 2,
    modules: list[str] | None = None,
) -> Ship:
    return Ship(name, crew, ["chemical engine", "life support"] if modules is None else modules)


@pytest.fixture
def a_ship():
    return _a_ship


@pytest.fixture
def any_ship() -> Ship:
    return _a_ship()
