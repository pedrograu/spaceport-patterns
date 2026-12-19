from dataclasses import dataclass


@dataclass(frozen=True)
class CourseSnapshot:
    _position: str
    _heading: int
    _fuel: int


class NavigationComputer:
    def __init__(self, position: str, heading: int, fuel: int) -> None:
        _check_heading(heading)
        if fuel < 0:
            raise ValueError(f"Fuel cannot be negative, was {fuel} t")
        self._position = position
        self._heading = heading
        self._fuel = fuel

    @property
    def status(self) -> str:
        return f"{self._position}, heading {self._heading:03d}, fuel {self._fuel} t"

    def correct_course(self, new_heading: int, burn_tonnes: int) -> None:
        _check_heading(new_heading)
        if burn_tonnes < 1:
            raise ValueError(f"A burn must use at least 1 t of fuel, was {burn_tonnes} t")
        if burn_tonnes > self._fuel:
            raise ValueError(f"Not enough fuel for a {burn_tonnes} t burn: {self._fuel} t left")
        self._heading = new_heading
        self._fuel -= burn_tonnes

    def save(self) -> CourseSnapshot:
        return CourseSnapshot(self._position, self._heading, self._fuel)

    def restore(self, snapshot: CourseSnapshot) -> None:
        self._position = snapshot._position
        self._heading = snapshot._heading
        self._fuel = snapshot._fuel


def _check_heading(heading: int) -> None:
    if not 0 <= heading <= 359:
        raise ValueError(f"Heading must be between 0 and 359, was {heading}")
