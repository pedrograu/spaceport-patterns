package spaceport.patterns.prototype;

import java.util.List;

public final class PrototypeDemo {

    public static void main(String[] args) {
        var courierTemplate = new Ship("Standard courier", 2,
                List.of("chemical engine", "life support", "cargo bay 20 t"));
        var catalogue = new ShipCatalogue();
        catalogue.register("standard courier", courierTemplate);
        catalogue.register("ore hauler",
                new Ship("Ore hauler", 4, List.of("ion engine", "life support", "cargo bay 300 t")));

        var swift = catalogue.create("standard courier");
        swift.rename("Swift");
        swift.addModule("deep-space comms");
        var spare = catalogue.create("standard courier");
        var oreMule = catalogue.create("ore hauler");
        oreMule.rename("Ore Mule");

        print("Courier 1", swift);
        print("Courier 2", spare);
        print("Template", courierTemplate);
        print("Hauler", oreMule);

        System.out.println("Ordering a heavy tug...");
        try {
            catalogue.create("heavy tug");
        } catch (IllegalArgumentException rejection) {
            System.out.println("Rejected: " + rejection.getMessage());
        }
    }

    private static void print(String label, Ship ship) {
        System.out.printf("%-9s -> %s (crew %d): %s%n",
                label, ship.name(), ship.crew(), String.join(", ", ship.modules()));
    }
}
