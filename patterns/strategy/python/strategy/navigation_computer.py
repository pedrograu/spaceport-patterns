from strategy.route import Place, Route
from strategy.route_strategy import RouteStrategy
from strategy.star_chart import StarChart


class NavigationComputer:
    def __init__(self, chart: StarChart, strategy: RouteStrategy) -> None:
        self.chart = chart
        self.strategy = strategy

    def plot(self, origin: Place, destination: Place) -> Route:
        candidates = self.chart.routes_between(origin, destination)
        if not candidates:
            raise ValueError(f"No route from {origin.name} to {destination.name}")
        return self.strategy(candidates)
