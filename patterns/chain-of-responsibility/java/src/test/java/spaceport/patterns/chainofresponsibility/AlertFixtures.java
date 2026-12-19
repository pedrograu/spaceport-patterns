package spaceport.patterns.chainofresponsibility;

final class AlertFixtures {

    private AlertFixtures() {
    }

    static AlertBuilder anAlert() {
        return new AlertBuilder();
    }

    static AlertHandler aCrewedShipChain() {
        AlertHandler head = new OnboardComputer();
        head.then(new Crew()).then(new MissionControl()).then(new Director());
        return head;
    }

    static AlertHandler aProbeChain() {
        AlertHandler head = new OnboardComputer();
        head.then(new MissionControl()).then(new Director());
        return head;
    }

    static AlertHandler aNextHandler() {
        return new AlertHandler() {
            @Override
            public Resolution handle(Alert alert) {
                return Resolution.by("Next in line", alert);
            }
        };
    }

    static final class AlertBuilder {

        private String ship = "any-ship";
        private String description = "any-description";
        private Severity severity = Severity.MINOR;

        AlertBuilder ship(String ship) {
            this.ship = ship;
            return this;
        }

        AlertBuilder description(String description) {
            this.description = description;
            return this;
        }

        AlertBuilder severity(Severity severity) {
            this.severity = severity;
            return this;
        }

        Alert build() {
            return new Alert(ship, description, severity);
        }
    }
}
