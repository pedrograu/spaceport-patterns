from builder.ship import Comms, Engine, Ship


def main() -> None:
    swift = Ship(
        name="Swift",
        engine=Engine.CHEMICAL,
        cargo_tonnes=20,
        crew=2,
        life_support=True,
    )
    lookout = Ship(name="Lookout", comms=Comms.DEEP_SPACE)

    report(swift)
    report(lookout)

    print("Ordering Ore Mule with a crew of 4 and no life support...")
    try:
        Ship(name="Ore Mule", cargo_tonnes=300, crew=4)
    except ValueError as rejection:
        print(f"Rejected: {rejection}")


def report(ship: Ship) -> None:
    life_support = "life support" if ship.life_support else "no life support"
    print(
        f"{ship.name:<8} {ship.engine.value} engine, {ship.cargo_tonnes} t cargo, "
        f"crew {ship.crew}, {life_support}, {ship.comms.value} comms"
    )


if __name__ == "__main__":
    main()
