from dataclasses import dataclass
from enum import IntEnum


class Severity(IntEnum):
    MINOR = 1
    MODERATE = 2
    SERIOUS = 3
    EMERGENCY = 4


@dataclass(frozen=True)
class Alert:
    ship: str
    description: str
    severity: Severity


@dataclass(frozen=True)
class Resolution:
    alert: Alert
    handled_by: str | None

    @property
    def handled(self) -> bool:
        return self.handled_by is not None
