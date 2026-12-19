from collections.abc import Iterable

from composite.fleet_part import FleetPart, ShipModule, summary


class Group:
    def __init__(self, name: str, parts: Iterable[FleetPart]) -> None:
        self.name = name
        self._parts = list(parts)

    @property
    def mass_tonnes(self) -> int:
        return sum(part.mass_tonnes for part in self._parts)

    def describe(self) -> list[str]:
        return [summary(self)] + [f"  {line}" for part in self._parts for line in part.describe()]


class Ship(Group):
    def __init__(self, name: str, *modules: ShipModule) -> None:
        super().__init__(name, modules)


class Squadron(Group):
    def __init__(self, name: str, *parts: FleetPart) -> None:
        super().__init__(name, parts)
