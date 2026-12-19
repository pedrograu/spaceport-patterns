class SolarPanels:
    def __init__(self) -> None:
        self.is_deployed = False

    def deploy(self) -> None:
        self.is_deployed = True

    def retract(self) -> None:
        self.is_deployed = False


class CargoBay:
    def __init__(self) -> None:
        self.is_open = False

    def open(self) -> None:
        self.is_open = True

    def close(self) -> None:
        self.is_open = False


class Thrusters:
    def __init__(self) -> None:
        self.speed = 0

    def fire(self, seconds: int) -> None:
        self.speed += seconds

    def fire_reverse(self, seconds: int) -> None:
        self.speed -= seconds
