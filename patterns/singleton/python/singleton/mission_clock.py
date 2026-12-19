class _MissionClock:
    def __init__(self) -> None:
        self._elapsed_seconds = 0

    def advance(self, seconds: int) -> None:
        if seconds < 0:
            raise ValueError("The mission clock cannot run backwards")
        self._elapsed_seconds += seconds

    def elapsed_seconds(self) -> int:
        return self._elapsed_seconds

    def reading(self) -> str:
        return f"T+{self._elapsed_seconds} s"


mission_clock = _MissionClock()
