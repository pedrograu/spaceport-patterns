from abc import ABC, abstractmethod
from typing import Callable


class PreflightChecklist(ABC):
    ship: str

    def __init__(self, log: Callable[[str], None] = print) -> None:
        self.log = log

    def run(self) -> None:
        self.check_hull()
        self.check_fuel()
        self.check_cargo()
        if self.needs_crew_briefing():
            self.brief_crew()
        self.record("cleared for launch")

    @abstractmethod
    def check_cargo(self) -> None: ...

    def needs_crew_briefing(self) -> bool:
        return True

    def record(self, step: str) -> None:
        self.log(f"{self.ship}: {step}")

    def check_hull(self) -> None:
        self.record("hull sealed")

    def check_fuel(self) -> None:
        self.record("fuel tanks full")

    def brief_crew(self) -> None:
        self.record("crew briefed")


class HaulerPreflight(PreflightChecklist):
    ship = "Hauler"

    def check_cargo(self) -> None:
        self.record("bulk cargo strapped down")


class CourierPreflight(PreflightChecklist):
    ship = "Courier"

    def check_cargo(self) -> None:
        self.record("valuables locked in the safe")


class ProbePreflight(PreflightChecklist):
    ship = "Probe"

    def check_cargo(self) -> None:
        self.record("instruments stowed")

    def needs_crew_briefing(self) -> bool:
        return False
