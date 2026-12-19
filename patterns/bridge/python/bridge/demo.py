from bridge.beacon import DistressBeacon, PositionBeacon
from bridge.transmitter import LaserTransmitter, RadioTransmitter


def main() -> None:
    radio = RadioTransmitter(print)
    laser = LaserTransmitter("Tycho", print)

    position = PositionBeacon("Swift", "2 days out of Luna, bound for Mars", radio)
    distress = DistressBeacon("Swift", "hull damaged by the flare", radio)

    print("Swift reports its position by radio.")
    position.broadcast()

    print("A solar flare knocks out the radio. Swift switches its beacons to laser.")
    position.transmitter = laser
    distress.transmitter = laser
    distress.broadcast()
    position.broadcast()


if __name__ == "__main__":
    main()
