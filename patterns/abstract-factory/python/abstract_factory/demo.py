from abstract_factory.europa_modules import EuropaModules
from abstract_factory.mars_modules import MarsModules
from abstract_factory.ship_assembly import Hauler, ShipAssembly


def main() -> None:
    mars_hauler = ShipAssembly(MarsModules()).build_hauler()
    europa_hauler = ShipAssembly(EuropaModules()).build_hauler()

    report("Mars hauler", mars_hauler)
    report("Europa hauler", europa_hauler)


def report(name: str, hauler: Hauler) -> None:
    print(name)
    print(f"  Engine:       {hauler.engine.description}")
    print(f"  Life support: {hauler.life_support.description}")
    print(f"  Comms:        {hauler.comms.description}")


if __name__ == "__main__":
    main()
