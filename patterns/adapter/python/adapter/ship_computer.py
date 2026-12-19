from adapter.telemetry_reading import TelemetryReading


class ShipComputer:
    def __init__(self, ship: str, fuel_percent: int, hull_kelvin: int) -> None:
        self._ship = ship
        self._fuel_percent = fuel_percent
        self._hull_kelvin = hull_kelvin

    def reading(self) -> TelemetryReading:
        return TelemetryReading(self._ship, self._fuel_percent, self._hull_kelvin)
