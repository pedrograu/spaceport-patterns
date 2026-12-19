from typing import Protocol

from command.hauler_systems import CargoBay, SolarPanels, Thrusters


class Command(Protocol):
    description: str

    def execute(self) -> None: ...

    def undo(self) -> None: ...


class DeploySolarPanels:
    description = "Deploy solar panels"

    def __init__(self, panels: SolarPanels) -> None:
        self.panels = panels
        self.were_deployed = False

    def execute(self) -> None:
        self.were_deployed = self.panels.is_deployed
        self.panels.deploy()

    def undo(self) -> None:
        if not self.were_deployed:
            self.panels.retract()


class OpenCargoBay:
    description = "Open cargo bay"

    def __init__(self, bay: CargoBay) -> None:
        self.bay = bay
        self.was_open = False

    def execute(self) -> None:
        self.was_open = self.bay.is_open
        self.bay.open()

    def undo(self) -> None:
        if not self.was_open:
            self.bay.close()


class FireThrusters:
    def __init__(self, thrusters: Thrusters, seconds: int) -> None:
        if seconds < 1:
            raise ValueError("A burn must last at least 1 s")
        self.thrusters = thrusters
        self.seconds = seconds
        self.description = f"Fire thrusters for {seconds} s"

    def execute(self) -> None:
        self.thrusters.fire(self.seconds)

    def undo(self) -> None:
        self.thrusters.fire_reverse(self.seconds)


class MacroCommand:
    def __init__(self, description: str, *commands: Command) -> None:
        self.description = description
        self.commands = commands

    def execute(self) -> None:
        for command in self.commands:
            command.execute()

    def undo(self) -> None:
        for command in reversed(self.commands):
            command.undo()
