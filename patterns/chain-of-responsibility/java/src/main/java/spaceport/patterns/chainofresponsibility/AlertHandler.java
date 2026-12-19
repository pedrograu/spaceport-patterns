package spaceport.patterns.chainofresponsibility;

public abstract class AlertHandler {

    private AlertHandler next;

    public AlertHandler then(AlertHandler next) {
        this.next = next;
        return next;
    }

    public abstract Resolution handle(Alert alert);

    protected Resolution passOn(Alert alert) {
        if (next == null) {
            return Resolution.unhandled(alert);
        }
        return next.handle(alert);
    }
}
