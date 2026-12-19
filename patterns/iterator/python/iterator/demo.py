from iterator.cargo_bays import PriorityCargoBay, SlottedCargoBay
from iterator.manifest_printer import ManifestPrinter
from iterator.shipment import Place, Shipment


def main() -> None:
    hauler = SlottedCargoBay(5)
    hauler.load(0, Shipment("Mining drills", 30, Place.MARS))
    hauler.load(2, Shipment("Water ice", 55, Place.EARTH))
    hauler.load(4, Shipment("Habitat panels", 20, Place.EUROPA))

    courier = PriorityCargoBay()
    courier.load(2, Shipment("Survey drones", 3, Place.MARS))
    courier.load(1, Shipment("Medical supplies", 2, Place.EUROPA))
    courier.load(1, Shipment("Lab samples", 1, Place.EARTH))

    printer = ManifestPrinter(print)
    printer.print("Hauler", hauler)
    printer.print("Courier Swift", courier)


if __name__ == "__main__":
    main()
