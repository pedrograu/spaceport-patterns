from proxy.caching_probe_link import CachingProbeLink


class TestOnTheFirstRequest:
    def test_asks_the_probe(self, a_remote_probe, a_mission_clock):
        probe = a_remote_probe()
        under_test = CachingProbeLink(probe, a_mission_clock(), window_seconds=60)

        under_test.status()

        assert probe.round_trips == 1

    def test_returns_the_probe_status(self, a_remote_probe, a_mission_clock, any_probe_status):
        under_test = CachingProbeLink(a_remote_probe(any_probe_status), a_mission_clock(), window_seconds=60)

        assert under_test.status() == any_probe_status


class TestWithinTheWindow:
    def test_does_not_ask_the_probe_again(self, a_remote_probe, a_mission_clock):
        probe = a_remote_probe()
        clock = a_mission_clock()
        under_test = CachingProbeLink(probe, clock, window_seconds=60)
        under_test.status()
        clock.now = 59

        under_test.status()

        assert probe.round_trips == 1

    def test_returns_the_cached_status_even_if_the_probe_changed(self, a_remote_probe, a_mission_clock, a_probe_status):
        first = a_probe_status(fuel_percent=82)
        probe = a_remote_probe(first)
        clock = a_mission_clock()
        under_test = CachingProbeLink(probe, clock, window_seconds=60)
        under_test.status()
        probe.readings = a_probe_status(fuel_percent=81)
        clock.now = 59

        assert under_test.status() == first


class TestAfterTheWindow:
    def test_asks_the_probe_again(self, a_remote_probe, a_mission_clock):
        probe = a_remote_probe()
        clock = a_mission_clock()
        under_test = CachingProbeLink(probe, clock, window_seconds=60)
        under_test.status()
        clock.now = 60

        under_test.status()

        assert probe.round_trips == 2

    def test_returns_the_new_status(self, a_remote_probe, a_mission_clock, a_probe_status):
        probe = a_remote_probe(a_probe_status(fuel_percent=82))
        clock = a_mission_clock()
        under_test = CachingProbeLink(probe, clock, window_seconds=60)
        under_test.status()
        later = a_probe_status(fuel_percent=81)
        probe.readings = later
        clock.now = 60

        assert under_test.status() == later

    def test_starts_a_new_window_from_the_second_request(self, a_remote_probe, a_mission_clock):
        probe = a_remote_probe()
        clock = a_mission_clock()
        under_test = CachingProbeLink(probe, clock, window_seconds=60)
        under_test.status()
        clock.now = 60
        under_test.status()
        clock.now = 119

        under_test.status()

        assert probe.round_trips == 2
