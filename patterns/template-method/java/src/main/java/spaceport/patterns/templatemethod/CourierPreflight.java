package spaceport.patterns.templatemethod;

import java.util.function.Consumer;

public final class CourierPreflight extends PreflightChecklist {

    public CourierPreflight(Consumer<String> log) {
        super("Courier", log);
    }

    @Override
    protected void checkCargo() {
        record("valuables locked in the safe");
    }
}
