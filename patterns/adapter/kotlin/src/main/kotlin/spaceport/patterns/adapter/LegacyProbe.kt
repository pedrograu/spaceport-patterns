package spaceport.patterns.adapter

class LegacyProbe(val name: String, private val frame: String) {

    fun transmit(): String = frame
}
