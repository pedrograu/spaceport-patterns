import pytest

from proxy.caching_probe_link import CachingProbeLink

LINKS = pytest.mark.parametrize(
    "link_to",
    [lambda probe: probe, lambda probe: CachingProbeLink(probe, lambda: 0, window_seconds=60)],
    ids=["remote_probe", "caching_probe_link"],
)


class TestContract:
    @LINKS
    def test_returns_the_status_the_probe_holds(self, link_to, a_probe_status, a_remote_probe):
        readings = a_probe_status(probe="Lantern", fuel_percent=82, hull_celsius=-40)
        under_test = link_to(a_remote_probe(readings))

        assert under_test.status() == readings

    @LINKS
    def test_reaches_the_probe_for_the_first_request(self, link_to, a_remote_probe):
        probe = a_remote_probe()
        under_test = link_to(probe)

        under_test.status()

        assert probe.round_trips == 1
