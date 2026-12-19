from typing import Callable, Protocol

Channel = Callable[[str], None]


class Transmitter(Protocol):
    def send(self, text: str) -> None: ...


class RadioTransmitter:
    def __init__(self, channel: Channel) -> None:
        self._channel = channel

    def send(self, text: str) -> None:
        self._channel(f"[radio, all ships in range] {text}")


class LaserTransmitter:
    def __init__(self, target: str, channel: Channel) -> None:
        if not target.strip():
            raise ValueError("A laser transmitter needs a target")
        self._target = target
        self._channel = channel

    def send(self, text: str) -> None:
        self._channel(f"[laser to {self._target}] {text}")
