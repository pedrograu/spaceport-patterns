from proxy.caching_probe_link import CachingProbeLink
from proxy.dashboard import Dashboard
from proxy.probe_link import ProbeStatus
from proxy.remote_probe import RemoteProbe


def main() -> None:
    now = 0
    lantern = RemoteProbe(ProbeStatus("Lantern", fuel_percent=82, hull_celsius=-40))
    dashboard = Dashboard(CachingProbeLink(lantern, lambda: now, window_seconds=60))

    def refresh_at(second: int) -> None:
        nonlocal now
        now = second
        print(f"{f'T+{second} s':<7} {dashboard.refresh()}")

    refresh_at(0)
    refresh_at(20)
    refresh_at(40)
    lantern.readings = ProbeStatus("Lantern", fuel_percent=81, hull_celsius=-38)
    refresh_at(90)

    print(f"Signal round trips: {lantern.round_trips}")


if __name__ == "__main__":
    main()
