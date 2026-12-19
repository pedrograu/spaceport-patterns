package spaceport.patterns.bridge

abstract class Beacon(protected val ship: String, var transmitter: Transmitter) {

    init {
        require(ship.isNotBlank()) { "A beacon needs a ship name" }
    }

    fun broadcast() = transmitter.send(message())

    protected abstract fun message(): String
}

class DistressBeacon(ship: String, private val problem: String, transmitter: Transmitter) : Beacon(ship, transmitter) {

    init {
        require(problem.isNotBlank()) { "A distress beacon needs a problem" }
    }

    override fun message() = "MAYDAY $ship: $problem"
}

class PositionBeacon(ship: String, private val position: String, transmitter: Transmitter) : Beacon(ship, transmitter) {

    init {
        require(position.isNotBlank()) { "A position beacon needs a position" }
    }

    override fun message() = "POSITION $ship: $position"
}
