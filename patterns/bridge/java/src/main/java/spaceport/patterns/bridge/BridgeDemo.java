package spaceport.patterns.bridge;

public final class BridgeDemo {

    public static void main(String[] args) {
        var radio = new RadioTransmitter(System.out::println);
        var laser = new LaserTransmitter("Tycho", System.out::println);

        var position = new PositionBeacon("Swift", "2 days out of Luna, bound for Mars", radio);
        var distress = new DistressBeacon("Swift", "hull damaged by the flare", radio);

        System.out.println("Swift reports its position by radio.");
        position.broadcast();

        System.out.println("A solar flare knocks out the radio. Swift switches its beacons to laser.");
        position.switchTo(laser);
        distress.switchTo(laser);
        distress.broadcast();
        position.broadcast();
    }
}
