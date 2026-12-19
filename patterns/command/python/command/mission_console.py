from typing import Callable

from command.commands import Command

Screen = Callable[[str], None]


class MissionConsole:
    def __init__(self, screen: Screen) -> None:
        self.screen = screen
        self._history: list[Command] = []

    def run(self, command: Command) -> None:
        command.execute()
        self._history.append(command)
        self.screen(f"Run:  {command.description}")

    def undo_last(self) -> None:
        if not self._history:
            raise RuntimeError("Nothing to undo")
        command = self._history.pop()
        command.undo()
        self.screen(f"Undo: {command.description}")
