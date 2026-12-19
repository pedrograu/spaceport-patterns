from typing import Callable

from memento.navigation_computer import CourseSnapshot, NavigationComputer

Log = Callable[[str], None]


class FlightRecorder:
    def __init__(self, computer: NavigationComputer, log: Log) -> None:
        self.computer = computer
        self.log = log
        self._snapshots: list[CourseSnapshot] = []

    def save(self) -> None:
        self._snapshots.append(self.computer.save())
        self.log("Recorder: course saved")

    def restore_last(self) -> None:
        if not self._snapshots:
            raise RuntimeError("No saved course to restore")
        self.computer.restore(self._snapshots.pop())
        self.log("Recorder: course restored")
