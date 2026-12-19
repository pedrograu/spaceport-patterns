from dataclasses import dataclass
from typing import Protocol


class FleetPart(Protocol):
    @property
    def name(self) -> str: ...

    @property
    def mass_tonnes(self) -> int: ...

    def describe(self) -> list[str]: ...


def summary(part: FleetPart) -> str:
    return f"{part.name}: {part.mass_tonnes} t"


@dataclass(frozen=True)
class ShipModule:
    name: str
    mass_tonnes: int

    def __post_init__(self) -> None:
        if self.mass_tonnes <= 0:
            raise ValueError(f"Mass must be positive: {self.mass_tonnes} t")

    def describe(self) -> list[str]:
        return [summary(self)]
