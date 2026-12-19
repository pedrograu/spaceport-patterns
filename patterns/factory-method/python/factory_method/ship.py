from typing import Protocol


class Ship(Protocol):
    name: str
    feature: str


class DustRunner:
    name = "Dust Runner"
    feature = "sealed against dust storms"


class IceBreaker:
    name = "Ice Breaker"
    feature = "hull heated against the ice"
