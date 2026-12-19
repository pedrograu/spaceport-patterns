package spaceport.patterns.adapter

class Dashboard(private val sources: List<TelemetrySource>, private val screen: (String) -> Unit) {

    fun refresh() {
        sources.map { it.reading() }.forEach { reading ->
            screen("%-7s | fuel %d%%, hull %d K".format(reading.ship, reading.fuelPercent, reading.hullKelvin))
        }
    }
}
