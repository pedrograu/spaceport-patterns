package spaceport.patterns.proxy

class Dashboard(private val link: ProbeLink) {

    fun refresh(): String {
        val status = link.status()
        return "${status.probe}: fuel ${status.fuelPercent}%, hull ${status.hullCelsius} C"
    }
}
