from proxy.dashboard import Dashboard


class TestDashboard:
    def test_shows_the_probe_fuel_and_hull_temperature(self, a_remote_probe, a_probe_status):
        under_test = Dashboard(a_remote_probe(a_probe_status(probe="Lantern", fuel_percent=82, hull_celsius=-40)))

        assert under_test.refresh() == "Lantern: fuel 82%, hull -40 C"
