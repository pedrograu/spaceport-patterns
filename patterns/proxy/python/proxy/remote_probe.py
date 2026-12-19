from proxy.probe_link import ProbeStatus


class RemoteProbe:
    def __init__(self, readings: ProbeStatus) -> None:
        self.readings = readings
        self.round_trips = 0

    def status(self) -> ProbeStatus:
        self.round_trips += 1
        return self.readings
