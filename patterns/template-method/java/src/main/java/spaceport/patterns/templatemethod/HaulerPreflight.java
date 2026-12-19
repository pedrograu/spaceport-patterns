package spaceport.patterns.templatemethod;

import java.util.function.Consumer;

public final class HaulerPreflight extends PreflightChecklist {

    public HaulerPreflight(Consumer<String> log) {
        super("Hauler", log);
    }

    @Override
    protected void checkCargo() {
        record("bulk cargo strapped down");
    }
}
