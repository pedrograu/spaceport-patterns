package spaceport.patterns.proxy

fun anyProbeStatus() = aProbeStatus()

fun aProbeStatus(
    probe: String = "any-probe",
    fuelPercent: Int = 50,
    hullCelsius: Int = -20,
) = ProbeStatus(probe = probe, fuelPercent = fuelPercent, hullCelsius = hullCelsius)

fun aRemoteProbe(readings: ProbeStatus = anyProbeStatus()) = RemoteProbe(readings)
