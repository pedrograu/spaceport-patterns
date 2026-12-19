from typing import Callable

from adapter.telemetry_source import TelemetrySource

Screen = Callable[[str], None]


class Dashboard:
    def __init__(self, sources: list[TelemetrySource], screen: Screen) -> None:
        self._sources = list(sources)
        self._screen = screen

    def refresh(self) -> None:
        for source in self._sources:
            reading = source.reading()
            self._screen(f"{reading.ship:<7} | fuel {reading.fuel_percent}%, hull {reading.hull_kelvin} K")
