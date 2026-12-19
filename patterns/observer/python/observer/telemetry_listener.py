from typing import Callable

from observer.telemetry_reading import TelemetryReading

TelemetryListener = Callable[[TelemetryReading], None]
Screen = Callable[[str], None]


class FuelGauge:
    def __init__(self, screen: Screen) -> None:
        self.screen = screen

    def __call__(self, reading: TelemetryReading) -> None:
        self.screen(f"Fuel gauge  | {reading.ship}: {reading.fuel_percent}% fuel")


class HullTemperatureAlarm:
    def __init__(self, threshold_kelvin: int, screen: Screen) -> None:
        self.threshold_kelvin = threshold_kelvin
        self.screen = screen

    def __call__(self, reading: TelemetryReading) -> None:
        if reading.hull_kelvin > self.threshold_kelvin:
            self.screen(f"Hull alarm  | {reading.ship}: hull at {reading.hull_kelvin} K, above {self.threshold_kelvin} K!")


class MissionLog:
    def __init__(self, screen: Screen) -> None:
        self.screen = screen

    def __call__(self, reading: TelemetryReading) -> None:
        self.screen(f"Mission log | {reading.ship}: fuel {reading.fuel_percent}%, hull {reading.hull_kelvin} K")
