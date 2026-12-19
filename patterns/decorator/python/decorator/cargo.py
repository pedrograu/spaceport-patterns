from dataclasses import dataclass
from typing import Protocol

PRICE_PER_TONNE = 100


class Cargo(Protocol):
    def price(self) -> int: ...

    def description(self) -> str: ...


@dataclass(frozen=True)
class BasicShipment:
    weight_tonnes: int

    def __post_init__(self) -> None:
        if self.weight_tonnes <= 0:
            raise ValueError(f"Weight must be positive: {self.weight_tonnes} t")

    def price(self) -> int:
        return self.weight_tonnes * PRICE_PER_TONNE

    def description(self) -> str:
        return f"Basic shipment ({self.weight_tonnes} t)"
