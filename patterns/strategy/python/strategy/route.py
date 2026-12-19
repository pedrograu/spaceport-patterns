from dataclasses import dataclass
from enum import Enum, IntEnum, auto


class Place(Enum):
    EARTH = auto()
    LUNA = auto()
    MARS = auto()
    EUROPA = auto()


class Risk(IntEnum):
    LOW = 1
    MEDIUM = 2
    HIGH = 3


@dataclass(frozen=True)
class Route:
    name: str
    origin: Place
    destination: Place
    travel_days: int
    fuel_tonnes: int
    risk: Risk
