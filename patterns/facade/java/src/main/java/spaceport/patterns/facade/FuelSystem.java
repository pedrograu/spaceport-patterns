package spaceport.patterns.facade;

import java.util.function.Consumer;

public final class FuelSystem {

    private final Consumer<String> screen;

    public FuelSystem(Consumer<String> screen) {
        this.screen = screen;
    }

    public void fill(String ship) {
        screen.accept("Fuel system     | %s: tanks filled".formatted(ship));
    }

    public void drain(String ship) {
        screen.accept("Fuel system     | %s: tanks drained".formatted(ship));
    }
}
