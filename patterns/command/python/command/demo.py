from command.commands import DeploySolarPanels, FireThrusters, MacroCommand, OpenCargoBay
from command.hauler_systems import CargoBay, SolarPanels, Thrusters
from command.mission_console import MissionConsole


def main() -> None:
    panels = SolarPanels()
    bay = CargoBay()
    thrusters = Thrusters()
    console = MissionConsole(print)

    console.run(DeploySolarPanels(panels))
    console.run(FireThrusters(thrusters, seconds=10))
    console.run(MacroCommand("Prepare for docking", OpenCargoBay(bay), FireThrusters(thrusters, seconds=5)))
    report(panels, bay, thrusters)

    console.undo_last()
    report(panels, bay, thrusters)

    console.undo_last()
    report(panels, bay, thrusters)


def report(panels: SolarPanels, bay: CargoBay, thrusters: Thrusters) -> None:
    panel_state = "deployed" if panels.is_deployed else "retracted"
    bay_state = "open" if bay.is_open else "closed"
    print(f"Ship: panels {panel_state}, cargo bay {bay_state}, speed {thrusters.speed} m/s")


if __name__ == "__main__":
    main()
