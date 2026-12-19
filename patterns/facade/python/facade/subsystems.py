from typing import Callable

Screen = Callable[[str], None]


class FuelSystem:
    def __init__(self, screen: Screen) -> None:
        self.screen = screen

    def fill(self, ship: str) -> None:
        self.screen(f"Fuel system     | {ship}: tanks filled")

    def drain(self, ship: str) -> None:
        self.screen(f"Fuel system     | {ship}: tanks drained")


class Comms:
    def __init__(self, screen: Screen) -> None:
        self.screen = screen

    def check_link(self, ship: str) -> None:
        self.screen(f"Comms           | {ship}: link to launch control checked")


class FlightComputer:
    def __init__(self, screen: Screen) -> None:
        self.screen = screen

    def load_course(self, ship: str) -> None:
        self.screen(f"Flight computer | {ship}: course loaded")

    def ignite(self, ship: str) -> None:
        self.screen(f"Flight computer | {ship}: engines ignited")

    def shut_down(self, ship: str) -> None:
        self.screen(f"Flight computer | {ship}: engines shut down")


class DockingClamps:
    def __init__(self, screen: Screen) -> None:
        self.screen = screen

    def release(self, ship: str) -> None:
        self.screen(f"Docking clamps  | {ship}: released")

    def lock(self, ship: str) -> None:
        self.screen(f"Docking clamps  | {ship}: locked")
