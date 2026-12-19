from state.ship_state import Docked, ShipState


class Ship:
    def __init__(self, name: str) -> None:
        self.name = name
        self._state: ShipState = Docked()

    @property
    def status(self) -> str:
        return self._state.status

    def launch(self) -> None:
        self._state = self._state.launch(self)

    def reach_orbit(self) -> None:
        self._state = self._state.reach_orbit(self)

    def begin_landing(self) -> None:
        self._state = self._state.begin_landing(self)

    def touch_down(self) -> None:
        self._state = self._state.touch_down(self)
