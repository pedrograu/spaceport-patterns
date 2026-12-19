package spaceport.patterns.chainofresponsibility

fun anAlert(
    ship: String = "any-ship",
    description: String = "any-description",
    severity: Severity = Severity.MINOR,
) = Alert(ship = ship, description = description, severity = severity)

fun aCrewedShipChain() = AlertChain(onboardComputer, crew, missionControl, director)

fun aProbeChain() = AlertChain(onboardComputer, missionControl, director)
