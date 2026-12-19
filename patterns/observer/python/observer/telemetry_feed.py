from observer.telemetry_listener import TelemetryListener
from observer.telemetry_reading import TelemetryReading


class TelemetryFeed:
    def __init__(self) -> None:
        self._listeners: list[TelemetryListener] = []

    def subscribe(self, listener: TelemetryListener) -> None:
        self._listeners.append(listener)

    def unsubscribe(self, listener: TelemetryListener) -> None:
        if listener in self._listeners:
            self._listeners.remove(listener)

    def publish(self, reading: TelemetryReading) -> None:
        for listener in list(self._listeners):
            listener(reading)
