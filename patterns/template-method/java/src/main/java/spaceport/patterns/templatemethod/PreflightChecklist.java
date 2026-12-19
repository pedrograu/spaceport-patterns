package spaceport.patterns.templatemethod;

import java.util.function.Consumer;

public abstract class PreflightChecklist {

    private final String ship;
    private final Consumer<String> log;

    protected PreflightChecklist(String ship, Consumer<String> log) {
        this.ship = ship;
        this.log = log;
    }

    public final void run() {
        checkHull();
        checkFuel();
        checkCargo();
        if (needsCrewBriefing()) {
            briefCrew();
        }
        record("cleared for launch");
    }

    protected abstract void checkCargo();

    protected boolean needsCrewBriefing() {
        return true;
    }

    protected final void record(String step) {
        log.accept(ship + ": " + step);
    }

    private void checkHull() {
        record("hull sealed");
    }

    private void checkFuel() {
        record("fuel tanks full");
    }

    private void briefCrew() {
        record("crew briefed");
    }
}
