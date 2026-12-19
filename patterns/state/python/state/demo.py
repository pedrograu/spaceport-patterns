from typing import Callable

from state.ship import Ship
from state.ship_state import InvalidAction


def main() -> None:
    swift = Ship("Swift")
    print(f"Swift is {swift.status}")

    attempt(swift, "launch", swift.launch)
    attempt(swift, "reach orbit", swift.reach_orbit)
    attempt(swift, "touch down", swift.touch_down)
    attempt(swift, "begin landing", swift.begin_landing)
    attempt(swift, "touch down", swift.touch_down)


def attempt(ship: Ship, action: str, step: Callable[[], None]) -> None:
    try:
        step()
        outcome = ship.status
    except InvalidAction as rejected:
        outcome = str(rejected)
    print(f"{action:<13} -> {outcome}")


if __name__ == "__main__":
    main()
