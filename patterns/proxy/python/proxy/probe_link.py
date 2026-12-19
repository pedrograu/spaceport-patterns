from dataclasses import dataclass
from typing import Protocol


@dataclass(frozen=True)
class ProbeStatus:
    probe: str
    fuel_percent: int
    hull_celsius: int


class ProbeLink(Protocol):
    def status(self) -> ProbeStatus: ...
