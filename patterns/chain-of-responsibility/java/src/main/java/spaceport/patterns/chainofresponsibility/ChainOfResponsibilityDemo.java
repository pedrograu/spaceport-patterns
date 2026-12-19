package spaceport.patterns.chainofresponsibility;

import static spaceport.patterns.chainofresponsibility.Severity.EMERGENCY;
import static spaceport.patterns.chainofresponsibility.Severity.MINOR;
import static spaceport.patterns.chainofresponsibility.Severity.MODERATE;
import static spaceport.patterns.chainofresponsibility.Severity.SERIOUS;

public final class ChainOfResponsibilityDemo {

    public static void main(String[] args) {
        AlertHandler courier = new OnboardComputer();
        courier.then(new Crew()).then(new MissionControl()).then(new Director());

        report(courier.handle(new Alert("Swift", "cabin lights flickering", MINOR)));
        report(courier.handle(new Alert("Swift", "cargo bay door stuck", MODERATE)));
        report(courier.handle(new Alert("Swift", "main engine overheating", SERIOUS)));
        report(courier.handle(new Alert("Swift", "hull breach in the cargo bay", EMERGENCY)));

        System.out.println("Probes carry no crew, so their chain skips it.");
        AlertHandler probe = new OnboardComputer();
        probe.then(new MissionControl()).then(new Director());

        report(probe.handle(new Alert("Probe", "comms dish misaligned", MODERATE)));
    }

    private static void report(Resolution resolution) {
        var alert = resolution.alert();
        System.out.printf("%-9s %s: %s -> %s%n",
                alert.severity(), alert.ship(), alert.description(), resolution.handledBy().orElse("nobody"));
    }
}
