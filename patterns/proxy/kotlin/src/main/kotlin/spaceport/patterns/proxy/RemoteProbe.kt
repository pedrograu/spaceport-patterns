package spaceport.patterns.proxy

class RemoteProbe(var readings: ProbeStatus) : ProbeLink {

    var roundTrips = 0
        private set

    override fun status(): ProbeStatus {
        roundTrips++
        return readings
    }
}
