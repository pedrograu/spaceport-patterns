from prototype.ship import Ship
from prototype.ship_catalogue import ShipCatalogue


def main() -> None:
    courier_template = Ship("Standard courier", crew=2, modules=["chemical engine", "life support", "cargo bay 20 t"])
    catalogue = ShipCatalogue()
    catalogue.register("standard courier", courier_template)
    catalogue.register("ore hauler", Ship("Ore hauler", crew=4, modules=["ion engine", "life support", "cargo bay 300 t"]))

    swift = catalogue.create("standard courier")
    swift.rename("Swift")
    swift.add_module("deep-space comms")
    spare = catalogue.create("standard courier")
    ore_mule = catalogue.create("ore hauler")
    ore_mule.rename("Ore Mule")

    report("Courier 1", swift)
    report("Courier 2", spare)
    report("Template", courier_template)
    report("Hauler", ore_mule)

    print("Ordering a heavy tug...")
    try:
        catalogue.create("heavy tug")
    except ValueError as rejection:
        print(f"Rejected: {rejection}")


def report(label: str, ship: Ship) -> None:
    print(f"{label:<9} -> {ship.name} (crew {ship.crew}): {', '.join(ship.modules)}")


if __name__ == "__main__":
    main()
