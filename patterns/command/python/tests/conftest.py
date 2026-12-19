import pytest

from command.hauler_systems import CargoBay, SolarPanels, Thrusters


class RecordingCommand:
    def __init__(self, description: str, calls: list[str]) -> None:
        self.description = description
        self.calls = calls

    def execute(self) -> None:
        self.calls.append(f"execute {self.description}")

    def undo(self) -> None:
        self.calls.append(f"undo {self.description}")


class ShipSystems:
    def __init__(self) -> None:
        self.panels = SolarPanels()
        self.bay = CargoBay()
        self.thrusters = Thrusters()

    def snapshot(self) -> tuple[bool, bool, int]:
        return self.panels.is_deployed, self.bay.is_open, self.thrusters.speed


@pytest.fixture
def a_command():
    return RecordingCommand


@pytest.fixture
def any_command() -> RecordingCommand:
    return RecordingCommand("any-command", [])


@pytest.fixture
def a_ship_with_systems_off() -> ShipSystems:
    return ShipSystems()


@pytest.fixture
def a_ship_with_systems_on() -> ShipSystems:
    ship = ShipSystems()
    ship.panels.deploy()
    ship.bay.open()
    ship.thrusters.fire(20)
    return ship
