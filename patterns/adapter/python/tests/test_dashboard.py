from adapter.dashboard import Dashboard
from adapter.telemetry_reading import TelemetryReading


class TestWithSources:
    def test_shows_one_line_per_source_in_order(self, a_source):
        screen = []
        under_test = Dashboard(
            [
                a_source(TelemetryReading("Swift", 82, 640)),
                a_source(TelemetryReading("Lantern", 40, 210)),
            ],
            screen.append,
        )

        under_test.refresh()

        assert screen == [
            "Swift   | fuel 82%, hull 640 K",
            "Lantern | fuel 40%, hull 210 K",
        ]


class TestWithoutSources:
    def test_shows_nothing(self):
        screen = []
        under_test = Dashboard([], screen.append)

        under_test.refresh()

        assert screen == []
