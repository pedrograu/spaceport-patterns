package spaceport.patterns.factorymethod;

import java.util.function.Consumer;

public abstract class Shipyard {

    private final String name;
    private final Consumer<String> log;

    protected Shipyard(String name, Consumer<String> log) {
        this.name = name;
        this.log = log;
    }

    public final Ship deliver() {
        var ship = buildShip();
        log.accept(name + ": assembling " + ship.name());
        log.accept(name + ": testing " + ship.name() + ", " + ship.feature());
        log.accept(name + ": " + ship.name() + " fuelled and delivered");
        return ship;
    }

    protected abstract Ship buildShip();
}
