package spaceport.patterns.bridge

fun interface Transmitter {
    fun send(text: String)
}

class RadioTransmitter(private val channel: (String) -> Unit) : Transmitter {

    override fun send(text: String) = channel("[radio, all ships in range] $text")
}

class LaserTransmitter(private val target: String, private val channel: (String) -> Unit) : Transmitter {

    init {
        require(target.isNotBlank()) { "A laser transmitter needs a target" }
    }

    override fun send(text: String) = channel("[laser to $target] $text")
}
