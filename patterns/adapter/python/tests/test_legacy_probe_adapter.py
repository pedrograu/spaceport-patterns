import pytest

from adapter.legacy_probe import LegacyProbe
from adapter.legacy_probe_adapter import LegacyProbeAdapter
from adapter.telemetry_reading import TelemetryReading


class TestWithAWellFormedFrame:
    def test_takes_the_ship_name_from_the_probe(self):
        under_test = LegacyProbeAdapter(LegacyProbe("Lantern", "FUEL=40;TEMP=-63"))

        assert under_test.reading().ship == "Lantern"

    def test_reads_the_fuel_percentage(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("FUEL=40;TEMP=-63"))

        assert under_test.reading().fuel_percent == 40

    def test_converts_the_temperature_from_celsius_to_kelvin(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("FUEL=40;TEMP=-63"))

        assert under_test.reading().hull_kelvin == 210

    def test_accepts_the_fields_in_any_order(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("TEMP=-63;FUEL=40"))

        assert under_test.reading() == TelemetryReading("any-probe", 40, 210)

    def test_ignores_fields_it_does_not_know(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("FUEL=40;SIG=3;TEMP=-63"))

        assert under_test.reading() == TelemetryReading("any-probe", 40, 210)


class TestWithAMalformedFrame:
    def test_rejects_a_frame_without_fuel(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("TEMP=-63"))

        with pytest.raises(ValueError, match="^Frame from any-probe has no FUEL: TEMP=-63$"):
            under_test.reading()

    def test_rejects_a_frame_without_temperature(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("FUEL=40"))

        with pytest.raises(ValueError, match="^Frame from any-probe has no TEMP: FUEL=40$"):
            under_test.reading()

    def test_rejects_a_non_numeric_value(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("FUEL=forty;TEMP=-63"))

        with pytest.raises(ValueError, match="^Frame from any-probe has a non-numeric FUEL: FUEL=forty;TEMP=-63$"):
            under_test.reading()

    def test_rejects_a_field_without_an_equals_sign(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("FUEL40;TEMP=-63"))

        with pytest.raises(ValueError, match="^Frame from any-probe has a malformed field 'FUEL40': FUEL40;TEMP=-63$"):
            under_test.reading()

    def test_rejects_a_trailing_separator(self, a_legacy_probe):
        under_test = LegacyProbeAdapter(a_legacy_probe("FUEL=40;TEMP=-63;"))

        with pytest.raises(ValueError, match="^Frame from any-probe has a malformed field '': FUEL=40;TEMP=-63;$"):
            under_test.reading()
