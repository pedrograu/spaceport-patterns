import pytest

from adapter.legacy_probe import LegacyProbe
from adapter.legacy_probe_adapter import LegacyProbeAdapter
from adapter.ship_computer import ShipComputer

SOURCES = pytest.mark.parametrize(
    "under_test",
    [
        ShipComputer("any-ship", 50, 500),
        LegacyProbeAdapter(LegacyProbe("any-ship", "FUEL=50;TEMP=227")),
    ],
    ids=["ShipComputer", "LegacyProbeAdapter"],
)


class TestContract:
    @SOURCES
    def test_reports_the_reading_of_its_ship(self, under_test, any_reading):
        assert under_test.reading() == any_reading

    @SOURCES
    def test_gives_the_same_reading_when_asked_twice(self, under_test):
        assert under_test.reading() == under_test.reading()
