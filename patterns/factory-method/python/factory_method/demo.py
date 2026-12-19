from factory_method.shipyard import EuropaShipyard, MarsShipyard


def main() -> None:
    shipyards = [MarsShipyard(), EuropaShipyard()]

    for shipyard in shipyards:
        shipyard.deliver()


if __name__ == "__main__":
    main()
