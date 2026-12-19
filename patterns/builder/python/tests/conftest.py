import pytest

from builder.ship import Ship


@pytest.fixture
def a_crewed_ship():
    return lambda crew=2: Ship(name="any-ship", crew=crew, life_support=True)
