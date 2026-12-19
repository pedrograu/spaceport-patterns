package spaceport.patterns.bridge

fun main() {
    val radio = RadioTransmitter(::println)
    val laser = LaserTransmitter("Tycho", ::println)

    val position = PositionBeacon("Swift", "2 days out of Luna, bound for Mars", radio)
    val distress = DistressBeacon("Swift", "hull damaged by the flare", radio)

    println("Swift reports its position by radio.")
    position.broadcast()

    println("A solar flare knocks out the radio. Swift switches its beacons to laser.")
    position.transmitter = laser
    distress.transmitter = laser
    distress.broadcast()
    position.broadcast()
}
