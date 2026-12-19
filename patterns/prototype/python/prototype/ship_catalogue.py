from prototype.ship import Ship


class ShipCatalogue:
    def __init__(self) -> None:
        self._templates: dict[str, Ship] = {}

    def register(self, key: str, prototype: Ship) -> None:
        if key in self._templates:
            raise ValueError(f"A template named {key} is already registered")
        self._templates[key] = prototype

    def create(self, key: str) -> Ship:
        if key not in self._templates:
            raise ValueError(f"No template named {key}")
        return self._templates[key].copy()
