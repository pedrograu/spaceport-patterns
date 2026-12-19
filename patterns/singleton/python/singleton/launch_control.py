from singleton.mission_clock import mission_clock


class LaunchControl:
    def __init__(self) -> None:
        self.clock = mission_clock

    def burn(self, seconds: int) -> None:
        self.clock.advance(seconds)
