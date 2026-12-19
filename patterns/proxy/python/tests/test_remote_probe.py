from proxy.remote_probe import RemoteProbe


class TestRemoteProbe:
    def test_returns_the_readings_on_board(self, a_probe_status):
        readings = a_probe_status(fuel_percent=82, hull_celsius=-40)
        under_test = RemoteProbe(readings)

        assert under_test.status() == readings

    def test_returns_the_latest_readings_after_an_update(self, any_probe_status, a_probe_status):
        under_test = RemoteProbe(any_probe_status)
        latest = a_probe_status(fuel_percent=81)

        under_test.readings = latest

        assert under_test.status() == latest

    def test_makes_one_round_trip_per_status_request(self, any_probe_status):
        under_test = RemoteProbe(any_probe_status)

        for _ in range(3):
            under_test.status()

        assert under_test.round_trips == 3
