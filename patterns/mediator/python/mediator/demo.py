from mediator.colleagues import DockingPad, Ship, Tug
from mediator.docking_control import DockingControl


def main() -> None:
    control = DockingControl(
        pads=[DockingPad("Pad 1")],
        tugs=[Tug("Tug 1")],
        log=print,
    )

    swift = Ship("Swift", control)
    ore_mule = Ship("Ore Mule", control)

    swift.request_docking()
    ore_mule.request_docking()
    swift.depart()


if __name__ == "__main__":
    main()
