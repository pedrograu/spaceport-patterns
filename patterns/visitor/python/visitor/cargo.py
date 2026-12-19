from dataclasses import dataclass


def _require_positive_weight(weight_tonnes: int) -> None:
    if weight_tonnes <= 0:
        raise ValueError(f"Weight must be positive: {weight_tonnes} t")


@dataclass(frozen=True)
class BulkCargo:
    name: str
    weight_tonnes: int

    def __post_init__(self) -> None:
        _require_positive_weight(self.weight_tonnes)


@dataclass(frozen=True)
class HazardousCargo:
    name: str
    weight_tonnes: int
    hazard_class: int
    permit_on_board: bool

    def __post_init__(self) -> None:
        _require_positive_weight(self.weight_tonnes)
        if not 1 <= self.hazard_class <= 9:
            raise ValueError(f"Hazard class must be between 1 and 9: {self.hazard_class}")


@dataclass(frozen=True)
class PerishableCargo:
    name: str
    weight_tonnes: int
    temperature_logged: bool

    def __post_init__(self) -> None:
        _require_positive_weight(self.weight_tonnes)


Cargo = BulkCargo | HazardousCargo | PerishableCargo
