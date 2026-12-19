package spaceport.patterns.chainofresponsibility

import spaceport.patterns.chainofresponsibility.Severity.EMERGENCY
import spaceport.patterns.chainofresponsibility.Severity.MINOR
import spaceport.patterns.chainofresponsibility.Severity.MODERATE
import spaceport.patterns.chainofresponsibility.Severity.SERIOUS

fun main() {
    val courier = AlertChain(onboardComputer, crew, missionControl, director)

    report(courier.handle(Alert("Swift", "cabin lights flickering", MINOR)))
    report(courier.handle(Alert("Swift", "cargo bay door stuck", MODERATE)))
    report(courier.handle(Alert("Swift", "main engine overheating", SERIOUS)))
    report(courier.handle(Alert("Swift", "hull breach in the cargo bay", EMERGENCY)))

    println("Probes carry no crew, so their chain skips it.")
    val probe = AlertChain(onboardComputer, missionControl, director)

    report(probe.handle(Alert("Probe", "comms dish misaligned", MODERATE)))
}

private fun report(resolution: Resolution) {
    val alert = resolution.alert
    println("%-9s %s: %s -> %s".format(alert.severity, alert.ship, alert.description, resolution.handledBy ?: "nobody"))
}
