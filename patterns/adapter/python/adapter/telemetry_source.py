from typing import Protocol

from adapter.telemetry_reading import TelemetryReading


class TelemetrySource(Protocol):
    def reading(self) -> TelemetryReading: ...
