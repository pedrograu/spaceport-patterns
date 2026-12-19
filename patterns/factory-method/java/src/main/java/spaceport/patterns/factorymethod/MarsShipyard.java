package spaceport.patterns.factorymethod;

import java.util.function.Consumer;

public final class MarsShipyard extends Shipyard {

    public MarsShipyard(Consumer<String> log) {
        super("Mars shipyard", log);
    }

    @Override
    protected Ship buildShip() {
        return new DustRunner();
    }
}
