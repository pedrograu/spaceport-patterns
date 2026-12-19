package spaceport.patterns.composite;

public final class CompositeDemo {

    public static void main(String[] args) {
        FleetPart fleet = new Squadron("Lunar Freight",
                new Ship("Dust Runner",
                        new ShipModule("Engine", 300),
                        new ShipModule("Life support", 40),
                        new ShipModule("Cargo bay", 850)),
                new Ship("Swift",
                        new ShipModule("Engine", 60),
                        new ShipModule("Life support", 8),
                        new ShipModule("Comms", 10)));

        fleet.describe().forEach(System.out::println);
        System.out.println("Total mass: " + fleet.massTonnes() + " t");
    }
}
