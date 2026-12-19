package spaceport.patterns.chainofresponsibility

import spaceport.patterns.chainofresponsibility.Severity.EMERGENCY
import spaceport.patterns.chainofresponsibility.Severity.MINOR
import spaceport.patterns.chainofresponsibility.Severity.MODERATE
import spaceport.patterns.chainofresponsibility.Severity.SERIOUS

fun interface AlertHandler {
    fun handle(alert: Alert): Resolution?
}

private fun handlesUpTo(limit: Severity, name: String) = AlertHandler { alert ->
    if (alert.severity <= limit) Resolution(alert, handledBy = name) else null
}

val onboardComputer = handlesUpTo(MINOR, "Onboard computer")

val crew = handlesUpTo(MODERATE, "Crew")

val missionControl = handlesUpTo(SERIOUS, "Mission control")

val director = handlesUpTo(EMERGENCY, "Director")
