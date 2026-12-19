package spaceport.patterns.facade;

import java.util.function.Consumer;

public final class FlightComputer {

    private final Consumer<String> screen;

    public FlightComputer(Consumer<String> screen) {
        this.screen = screen;
    }

    public void loadCourse(String ship) {
        screen.accept("Flight computer | %s: course loaded".formatted(ship));
    }

    public void ignite(String ship) {
        screen.accept("Flight computer | %s: engines ignited".formatted(ship));
    }

    public void shutDown(String ship) {
        screen.accept("Flight computer | %s: engines shut down".formatted(ship));
    }
}
