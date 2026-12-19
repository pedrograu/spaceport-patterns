package spaceport.patterns.templatemethod;

import java.util.function.Consumer;

public final class ProbePreflight extends PreflightChecklist {

    public ProbePreflight(Consumer<String> log) {
        super("Probe", log);
    }

    @Override
    protected void checkCargo() {
        record("instruments stowed");
    }

    @Override
    protected boolean needsCrewBriefing() {
        return false;
    }
}
