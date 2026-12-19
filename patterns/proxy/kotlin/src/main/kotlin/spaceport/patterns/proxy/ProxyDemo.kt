package spaceport.patterns.proxy

fun main() {
    var now = 0L
    val lantern = RemoteProbe(ProbeStatus("Lantern", fuelPercent = 82, hullCelsius = -40))
    val dashboard = Dashboard(CachingProbeLink(lantern, { now }, windowSeconds = 60))

    fun refreshAt(second: Long) {
        now = second
        println("%-7s %s".format("T+$second s", dashboard.refresh()))
    }

    refreshAt(0)
    refreshAt(20)
    refreshAt(40)
    lantern.readings = ProbeStatus("Lantern", fuelPercent = 81, hullCelsius = -38)
    refreshAt(90)

    println("Signal round trips: ${lantern.roundTrips}")
}
