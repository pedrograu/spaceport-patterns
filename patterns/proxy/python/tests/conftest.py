import pytest

from proxy.probe_link import ProbeStatus
from proxy.remote_probe import RemoteProbe


def _a_probe_status(probe: str = "any-probe", fuel_percent: int = 50, hull_celsius: int = -20) -> ProbeStatus:
    return ProbeStatus(probe, fuel_percent, hull_celsius)


@pytest.fixture
def a_probe_status():
    return _a_probe_status


@pytest.fixture
def any_probe_status() -> ProbeStatus:
    return _a_probe_status()


@pytest.fixture
def a_remote_probe():
    return lambda readings=None: RemoteProbe(readings or _a_probe_status())


class _MissionClock:
    def __init__(self) -> None:
        self.now = 0

    def __call__(self) -> int:
        return self.now


@pytest.fixture
def a_mission_clock():
    return _MissionClock
