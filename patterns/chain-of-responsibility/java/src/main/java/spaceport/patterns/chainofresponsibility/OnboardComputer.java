package spaceport.patterns.chainofresponsibility;

public final class OnboardComputer extends AlertHandler {

    @Override
    public Resolution handle(Alert alert) {
        if (alert.severity().isAtMost(Severity.MINOR)) {
            return Resolution.by("Onboard computer", alert);
        }
        return passOn(alert);
    }
}
