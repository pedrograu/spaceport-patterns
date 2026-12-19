from abc import ABC, abstractmethod

from bridge.transmitter import Transmitter


class Beacon(ABC):
    def __init__(self, ship: str, transmitter: Transmitter) -> None:
        if not ship.strip():
            raise ValueError("A beacon needs a ship name")
        self.ship = ship
        self.transmitter = transmitter

    def broadcast(self) -> None:
        self.transmitter.send(self.message())

    @abstractmethod
    def message(self) -> str: ...


class DistressBeacon(Beacon):
    def __init__(self, ship: str, problem: str, transmitter: Transmitter) -> None:
        super().__init__(ship, transmitter)
        if not problem.strip():
            raise ValueError("A distress beacon needs a problem")
        self._problem = problem

    def message(self) -> str:
        return f"MAYDAY {self.ship}: {self._problem}"


class PositionBeacon(Beacon):
    def __init__(self, ship: str, position: str, transmitter: Transmitter) -> None:
        super().__init__(ship, transmitter)
        if not position.strip():
            raise ValueError("A position beacon needs a position")
        self._position = position

    def message(self) -> str:
        return f"POSITION {self.ship}: {self._position}"
