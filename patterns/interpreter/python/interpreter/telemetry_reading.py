from dataclasses import dataclass


@dataclass(frozen=True)
class TelemetryReading:
    ship: str
    fuel_percent: int
    hull_kelvin: int
