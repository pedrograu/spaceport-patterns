import pytest

from adapter.legacy_probe import LegacyProbe
from adapter.telemetry_reading import TelemetryReading


class _FixedSource:
    def __init__(self, reading: TelemetryReading) -> None:
        self._reading = reading

    def reading(self) -> TelemetryReading:
        return self._reading


@pytest.fixture
def any_reading() -> TelemetryReading:
    return TelemetryReading("any-ship", 50, 500)


@pytest.fixture
def a_legacy_probe():
    return lambda frame: LegacyProbe("any-probe", frame)


@pytest.fixture
def a_source():
    return _FixedSource
