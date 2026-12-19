class LegacyProbe:
    def __init__(self, name: str, frame: str) -> None:
        self.name = name
        self._frame = frame

    def transmit(self) -> str:
        return self._frame
