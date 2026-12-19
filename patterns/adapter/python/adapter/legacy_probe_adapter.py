from adapter.legacy_probe import LegacyProbe
from adapter.telemetry_reading import TelemetryReading

CELSIUS_TO_KELVIN = 273


class LegacyProbeAdapter:
    def __init__(self, probe: LegacyProbe) -> None:
        self._probe = probe

    def reading(self) -> TelemetryReading:
        frame = self._probe.transmit()
        fields = self._fields_of(frame)
        return TelemetryReading(
            self._probe.name,
            self._number(fields, "FUEL", frame),
            self._number(fields, "TEMP", frame) + CELSIUS_TO_KELVIN,
        )

    def _fields_of(self, frame: str) -> dict[str, str]:
        fields = {}
        for field in frame.split(";"):
            key, separator, value = field.partition("=")
            if not separator:
                raise self._malformed(f"has a malformed field '{field}'", frame)
            fields[key] = value
        return fields

    def _number(self, fields: dict[str, str], key: str, frame: str) -> int:
        if key not in fields:
            raise self._malformed(f"has no {key}", frame)
        try:
            return int(fields[key])
        except ValueError:
            raise self._malformed(f"has a non-numeric {key}", frame) from None

    def _malformed(self, problem: str, frame: str) -> ValueError:
        return ValueError(f"Frame from {self._probe.name} {problem}: {frame}")
