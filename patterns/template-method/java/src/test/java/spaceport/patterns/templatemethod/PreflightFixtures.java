package spaceport.patterns.templatemethod;

import java.util.function.Consumer;

final class PreflightFixtures {

    private PreflightFixtures() {
    }

    static PreflightChecklist anyChecklist(Consumer<String> log) {
        return aChecklist("any-ship", "any-cargo-step", true, log);
    }

    static PreflightChecklist aChecklist(String ship, String cargoStep, boolean crewed, Consumer<String> log) {
        return new PreflightChecklist(ship, log) {

            @Override
            protected void checkCargo() {
                record(cargoStep);
            }

            @Override
            protected boolean needsCrewBriefing() {
                return crewed;
            }
        };
    }
}
