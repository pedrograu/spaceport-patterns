from enum import Enum, auto
from typing import Protocol


class Site(Enum):
    MARS = auto()
    EUROPA = auto()


class Engine(Protocol):
    site: Site
    description: str


class LifeSupport(Protocol):
    site: Site
    description: str


class Comms(Protocol):
    site: Site
    description: str
