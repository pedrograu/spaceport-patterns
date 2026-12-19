package spaceport.patterns.chainofresponsibility;

public final class Crew extends AlertHandler {

    @Override
    public Resolution handle(Alert alert) {
        if (alert.severity().isAtMost(Severity.MODERATE)) {
            return Resolution.by("Crew", alert);
        }
        return passOn(alert);
    }
}
