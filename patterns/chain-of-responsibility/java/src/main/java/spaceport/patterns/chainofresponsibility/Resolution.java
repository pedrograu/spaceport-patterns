package spaceport.patterns.chainofresponsibility;

import java.util.Optional;

public record Resolution(Alert alert, Optional<String> handledBy) {

    public static Resolution by(String handler, Alert alert) {
        return new Resolution(alert, Optional.of(handler));
    }

    public static Resolution unhandled(Alert alert) {
        return new Resolution(alert, Optional.empty());
    }

    public boolean handled() {
        return handledBy.isPresent();
    }
}
