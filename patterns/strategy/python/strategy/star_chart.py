from strategy.route import Place, Route


class StarChart:
    def __init__(self, routes: list[Route]) -> None:
        self._routes = list(routes)

    def routes_between(self, origin: Place, destination: Place) -> list[Route]:
        return [r for r in self._routes if r.origin == origin and r.destination == destination]
