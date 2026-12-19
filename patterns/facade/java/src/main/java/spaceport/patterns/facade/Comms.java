package spaceport.patterns.facade;

import java.util.function.Consumer;

public final class Comms {

    private final Consumer<String> screen;

    public Comms(Consumer<String> screen) {
        this.screen = screen;
    }

    public void checkLink(String ship) {
        screen.accept("Comms           | %s: link to launch control checked".formatted(ship));
    }
}
