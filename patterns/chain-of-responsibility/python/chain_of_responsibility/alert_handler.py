from typing import Callable

from chain_of_responsibility.alert import Alert, Resolution, Severity

AlertHandler = Callable[[Alert], Resolution | None]


def handles_up_to(limit: Severity, name: str) -> AlertHandler:
    def handle(alert: Alert) -> Resolution | None:
        return Resolution(alert, handled_by=name) if alert.severity <= limit else None

    return handle


onboard_computer = handles_up_to(Severity.MINOR, "Onboard computer")
crew = handles_up_to(Severity.MODERATE, "Crew")
mission_control = handles_up_to(Severity.SERIOUS, "Mission control")
director = handles_up_to(Severity.EMERGENCY, "Director")
