from adapter.dashboard import Dashboard
from adapter.legacy_probe import LegacyProbe
from adapter.legacy_probe_adapter import LegacyProbeAdapter
from adapter.ship_computer import ShipComputer


def main() -> None:
    swift = ShipComputer("Swift", fuel_percent=82, hull_kelvin=640)
    lantern = LegacyProbe("Lantern", "FUEL=40;TEMP=-63")

    print(f"Lantern transmits: {lantern.transmit()}")

    dashboard = Dashboard([swift, LegacyProbeAdapter(lantern)], print)

    print("Mission control dashboard:")
    dashboard.refresh()


if __name__ == "__main__":
    main()
