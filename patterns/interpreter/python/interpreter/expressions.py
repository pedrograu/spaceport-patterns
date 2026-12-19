from dataclasses import dataclass
from typing import Protocol

from interpreter.telemetry_reading import TelemetryReading


class Value(Protocol):
    def interpret(self, reading: TelemetryReading) -> int: ...


class Expression(Protocol):
    def interpret(self, reading: TelemetryReading) -> bool: ...


@dataclass(frozen=True)
class Fuel:
    def interpret(self, reading: TelemetryReading) -> int:
        return reading.fuel_percent


@dataclass(frozen=True)
class Hull:
    def interpret(self, reading: TelemetryReading) -> int:
        return reading.hull_kelvin


@dataclass(frozen=True)
class Constant:
    number: int

    def interpret(self, reading: TelemetryReading) -> int:
        return self.number


@dataclass(frozen=True)
class LessThan:
    left: Value
    right: Value

    def interpret(self, reading: TelemetryReading) -> bool:
        return self.left.interpret(reading) < self.right.interpret(reading)


@dataclass(frozen=True)
class GreaterThan:
    left: Value
    right: Value

    def interpret(self, reading: TelemetryReading) -> bool:
        return self.left.interpret(reading) > self.right.interpret(reading)


@dataclass(frozen=True)
class And:
    left: Expression
    right: Expression

    def interpret(self, reading: TelemetryReading) -> bool:
        return self.left.interpret(reading) and self.right.interpret(reading)


@dataclass(frozen=True)
class Or:
    left: Expression
    right: Expression

    def interpret(self, reading: TelemetryReading) -> bool:
        return self.left.interpret(reading) or self.right.interpret(reading)
