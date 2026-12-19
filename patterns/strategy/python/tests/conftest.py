import pytest

from strategy.route import Place, Risk, Route
from strategy.star_chart import StarChart


def _a_route(
    name: str = "any-route",
    origin: Place = Place.LUNA,
    destination: Place = Place.MARS,
    travel_days: int = 100,
    fuel_tonnes: int = 500,
    risk: Risk = Risk.MEDIUM,
) -> Route:
    return Route(name, origin, destination, travel_days, fuel_tonnes, risk)


@pytest.fixture
def a_route():
    return _a_route


@pytest.fixture
def any_route() -> Route:
    return _a_route()


@pytest.fixture
def a_star_chart():
    return lambda *routes: StarChart(list(routes))
