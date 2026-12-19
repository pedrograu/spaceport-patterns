from dataclasses import dataclass
from enum import Enum


class Engine(Enum):
    CHEMICAL = "chemical"
    ION = "ion"


class Comms(Enum):
    SHORT_RANGE = "short-range"
    DEEP_SPACE = "deep-space"


@dataclass(frozen=True, kw_only=True)
class Ship:
    name: str
    engine: Engine = Engine.ION
    cargo_tonnes: int = 0
    crew: int = 0
    life_support: bool = False
    comms: Comms = Comms.SHORT_RANGE

    def __post_init__(self) -> None:
        if not self.name.strip():
            raise ValueError("A ship needs a name")
        if self.cargo_tonnes < 0:
            raise ValueError("Cargo capacity cannot be negative")
        if self.crew < 0:
            raise ValueError("Crew cannot be negative")
        if self.crew > 0 and not self.life_support:
            raise ValueError("A crewed ship needs life support")
