from mediator.docking_control import DockingControl


class Ship:
    def __init__(self, name: str, control: DockingControl) -> None:
        self.name = name
        self._control = control

    def request_docking(self) -> None:
        self._control.request_docking(self)

    def depart(self) -> None:
        self._control.departed(self)


class DockingPad:
    def __init__(self, name: str) -> None:
        self.name = name
        self._occupied = False

    @property
    def is_free(self) -> bool:
        return not self._occupied

    def occupy(self) -> None:
        if self._occupied:
            raise RuntimeError(f"{self.name} is already occupied")
        self._occupied = True

    def release(self) -> None:
        if not self._occupied:
            raise RuntimeError(f"{self.name} is not occupied")
        self._occupied = False


class Tug:
    def __init__(self, name: str) -> None:
        self.name = name
        self._busy = False

    @property
    def is_free(self) -> bool:
        return not self._busy

    def assign(self) -> None:
        if self._busy:
            raise RuntimeError(f"{self.name} is already busy")
        self._busy = True

    def release(self) -> None:
        if not self._busy:
            raise RuntimeError(f"{self.name} is not busy")
        self._busy = False
