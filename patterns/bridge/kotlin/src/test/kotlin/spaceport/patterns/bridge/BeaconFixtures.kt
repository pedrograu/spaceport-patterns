package spaceport.patterns.bridge

class RecordingTransmitter : Transmitter {

    val sent = mutableListOf<String>()

    override fun send(text: String) {
        sent += text
    }
}

fun aRecordingTransmitter() = RecordingTransmitter()

fun anyTransmitter() = Transmitter { }

fun aPositionBeacon(
    transmitter: Transmitter = anyTransmitter(),
    ship: String = "any-ship",
    position: String = "any-position",
) = PositionBeacon(ship, position, transmitter)

fun aDistressBeacon(
    transmitter: Transmitter = anyTransmitter(),
    ship: String = "any-ship",
    problem: String = "any-problem",
) = DistressBeacon(ship, problem, transmitter)
