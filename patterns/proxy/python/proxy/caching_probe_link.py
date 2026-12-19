from typing import Callable

from proxy.probe_link import ProbeLink, ProbeStatus


class CachingProbeLink:
    def __init__(self, probe: ProbeLink, mission_clock: Callable[[], int], window_seconds: int) -> None:
        self._probe = probe
        self._mission_clock = mission_clock
        self._window_seconds = window_seconds
        self._cached: ProbeStatus | None = None
        self._fetched_at = 0

    def status(self) -> ProbeStatus:
        now = self._mission_clock()
        if self._cached is None or now - self._fetched_at >= self._window_seconds:
            self._cached = self._probe.status()
            self._fetched_at = now
        return self._cached
