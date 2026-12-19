from chain_of_responsibility.alert import Alert, Resolution, Severity
from chain_of_responsibility.alert_chain import AlertChain
from chain_of_responsibility.alert_handler import crew, director, mission_control, onboard_computer


def main() -> None:
    courier = AlertChain(onboard_computer, crew, mission_control, director)

    report(courier.handle(Alert("Swift", "cabin lights flickering", Severity.MINOR)))
    report(courier.handle(Alert("Swift", "cargo bay door stuck", Severity.MODERATE)))
    report(courier.handle(Alert("Swift", "main engine overheating", Severity.SERIOUS)))
    report(courier.handle(Alert("Swift", "hull breach in the cargo bay", Severity.EMERGENCY)))

    print("Probes carry no crew, so their chain skips it.")
    probe = AlertChain(onboard_computer, mission_control, director)

    report(probe.handle(Alert("Probe", "comms dish misaligned", Severity.MODERATE)))


def report(resolution: Resolution) -> None:
    alert = resolution.alert
    print(f"{alert.severity.name:<9} {alert.ship}: {alert.description} -> {resolution.handled_by or 'nobody'}")


if __name__ == "__main__":
    main()
