import pytest

from bridge.beacon import DistressBeacon, PositionBeacon


class RecordingTransmitter:
    def __init__(self) -> None:
        self.sent: list[str] = []

    def send(self, text: str) -> None:
        self.sent.append(text)


class _SilentTransmitter:
    def send(self, text: str) -> None:
        pass


@pytest.fixture
def a_recording_transmitter():
    return RecordingTransmitter


@pytest.fixture
def any_transmitter():
    return _SilentTransmitter()


@pytest.fixture
def a_position_beacon(any_transmitter):
    def make(transmitter=any_transmitter, ship="any-ship", position="any-position"):
        return PositionBeacon(ship, position, transmitter)

    return make


@pytest.fixture
def a_distress_beacon(any_transmitter):
    def make(transmitter=any_transmitter, ship="any-ship", problem="any-problem"):
        return DistressBeacon(ship, problem, transmitter)

    return make
