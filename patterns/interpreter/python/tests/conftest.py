from dataclasses import dataclass

import pytest

from interpreter.telemetry_reading import TelemetryReading


def _a_reading(ship: str = "any-ship", fuel_percent: int = 50, hull_kelvin: int = 500) -> TelemetryReading:
    return TelemetryReading(ship, fuel_percent, hull_kelvin)


@dataclass(frozen=True)
class _Fixed:
    result: bool

    def interpret(self, reading: TelemetryReading) -> bool:
        return self.result


@pytest.fixture
def a_reading():
    return _a_reading


@pytest.fixture
def any_reading() -> TelemetryReading:
    return _a_reading()


@pytest.fixture
def always() -> _Fixed:
    return _Fixed(True)


@pytest.fixture
def never() -> _Fixed:
    return _Fixed(False)
