from dataclasses import dataclass
from enum import Enum, auto


class Place(Enum):
    EARTH = auto()
    LUNA = auto()
    MARS = auto()
    EUROPA = auto()


@dataclass(frozen=True)
class Shipment:
    name: str
    weight_tonnes: int
    destination: Place
