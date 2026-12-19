from typing import Callable

from strategy.route import Route

RouteStrategy = Callable[[list[Route]], Route]


def fastest(routes: list[Route]) -> Route:
    return min(routes, key=lambda r: r.travel_days)


def fuel_efficient(routes: list[Route]) -> Route:
    return min(routes, key=lambda r: r.fuel_tonnes)


def safest(routes: list[Route]) -> Route:
    return min(routes, key=lambda r: (r.risk, r.travel_days))
