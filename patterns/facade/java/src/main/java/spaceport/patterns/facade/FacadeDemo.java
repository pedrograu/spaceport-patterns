package spaceport.patterns.facade;

import java.util.function.Consumer;

public final class FacadeDemo {

    public static void main(String[] args) {
        Consumer<String> screen = System.out::println;
        var launchSequence = new LaunchSequence(
                new FuelSystem(screen), new Comms(screen), new FlightComputer(screen), new DockingClamps(screen));

        launchSequence.launch("Swift");

        System.out.println("Engine warning before lift-off: launch control aborts.");
        launchSequence.abort("Swift");
    }
}
