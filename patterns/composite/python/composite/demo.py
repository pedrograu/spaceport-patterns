from composite.fleet_part import FleetPart, ShipModule
from composite.groups import Ship, Squadron


def main() -> None:
    fleet: FleetPart = Squadron(
        "Lunar Freight",
        Ship("Dust Runner", ShipModule("Engine", 300), ShipModule("Life support", 40), ShipModule("Cargo bay", 850)),
        Ship("Swift", ShipModule("Engine", 60), ShipModule("Life support", 8), ShipModule("Comms", 10)),
    )

    for line in fleet.describe():
        print(line)
    print(f"Total mass: {fleet.mass_tonnes} t")


if __name__ == "__main__":
    main()
