package spaceport.patterns.proxy

data class ProbeStatus(val probe: String, val fuelPercent: Int, val hullCelsius: Int)

fun interface ProbeLink {
    fun status(): ProbeStatus
}
