import pytest

from observer.telemetry_reading import TelemetryReading


def _a_reading(ship: str = "any-ship", fuel_percent: int = 50, hull_kelvin: int = 500) -> TelemetryReading:
    return TelemetryReading(ship, fuel_percent, hull_kelvin)


@pytest.fixture
def a_reading():
    return _a_reading


@pytest.fixture
def any_reading() -> TelemetryReading:
    return _a_reading()
