package spaceport.patterns.facade;

import java.util.function.Consumer;

final class LaunchFixtures {

    private LaunchFixtures() {
    }

    static String anyShip() {
        return "any-ship";
    }

    static LaunchSequence aLaunchSequence(Consumer<String> screen) {
        return new LaunchSequence(
                new FuelSystem(screen), new Comms(screen), new FlightComputer(screen), new DockingClamps(screen));
    }
}
