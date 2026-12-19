package spaceport.patterns.facade;

import java.util.function.Consumer;

public final class DockingClamps {

    private final Consumer<String> screen;

    public DockingClamps(Consumer<String> screen) {
        this.screen = screen;
    }

    public void release(String ship) {
        screen.accept("Docking clamps  | %s: released".formatted(ship));
    }

    public void lock(String ship) {
        screen.accept("Docking clamps  | %s: locked".formatted(ship));
    }
}
