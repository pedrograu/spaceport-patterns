from singleton.mission_clock import mission_clock


class DockingControl:
    def __init__(self) -> None:
        self.clock = mission_clock

    def mission_time(self) -> str:
        return self.clock.reading()
