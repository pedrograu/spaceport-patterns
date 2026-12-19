from singleton.docking_control import DockingControl
from singleton.launch_control import LaunchControl
from singleton.mission_clock import mission_clock


def main() -> None:
    launch = LaunchControl()
    docking = DockingControl()

    print(f"Mission clock starts at {mission_clock.reading()}")
    launch.burn(30)
    print("Launch control: engine burn of 30 s")
    print(f"Docking control reads {docking.mission_time()}")
    print(f"Same clock instance: {'yes' if launch.clock is docking.clock else 'no'}")


if __name__ == "__main__":
    main()
