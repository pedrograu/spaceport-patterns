from proxy.probe_link import ProbeLink


class Dashboard:
    def __init__(self, link: ProbeLink) -> None:
        self._link = link

    def refresh(self) -> str:
        status = self._link.status()
        return f"{status.probe}: fuel {status.fuel_percent}%, hull {status.hull_celsius} C"
