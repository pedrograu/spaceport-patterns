from dataclasses import dataclass

from flyweight.marker_type import MarkerType


@dataclass(frozen=True, slots=True)
class Marker:
    type: MarkerType
    x: int
    y: int

    def render(self) -> str:
        return self.type.render(self.x, self.y)
