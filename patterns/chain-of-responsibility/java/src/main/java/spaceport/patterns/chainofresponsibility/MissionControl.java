package spaceport.patterns.chainofresponsibility;

public final class MissionControl extends AlertHandler {

    @Override
    public Resolution handle(Alert alert) {
        if (alert.severity().isAtMost(Severity.SERIOUS)) {
            return Resolution.by("Mission control", alert);
        }
        return passOn(alert);
    }
}
