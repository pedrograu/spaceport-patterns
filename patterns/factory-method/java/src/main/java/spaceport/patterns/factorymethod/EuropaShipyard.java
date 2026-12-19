package spaceport.patterns.factorymethod;

import java.util.function.Consumer;

public final class EuropaShipyard extends Shipyard {

    public EuropaShipyard(Consumer<String> log) {
        super("Europa shipyard", log);
    }

    @Override
    protected Ship buildShip() {
        return new IceBreaker();
    }
}
