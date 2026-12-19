from flyweight.marker import Marker
from flyweight.marker_types import MarkerTypes


class StarChart:
    def __init__(self, types: MarkerTypes) -> None:
        self._types = types
        self._markers: list[Marker] = []

    def place(self, type_key: str, x: int, y: int) -> Marker:
        marker = Marker(self._types[type_key], x, y)
        self._markers.append(marker)
        return marker

    def markers(self) -> tuple[Marker, ...]:
        return tuple(self._markers)

    def marker_count(self) -> int:
        return len(self._markers)

    def type_count(self) -> int:
        return len(self._types)
