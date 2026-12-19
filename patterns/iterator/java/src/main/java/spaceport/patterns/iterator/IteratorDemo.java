package spaceport.patterns.iterator;

import static spaceport.patterns.iterator.Place.EARTH;
import static spaceport.patterns.iterator.Place.EUROPA;
import static spaceport.patterns.iterator.Place.MARS;

public final class IteratorDemo {

    public static void main(String[] args) {
        var hauler = new SlottedCargoBay(5);
        hauler.load(0, new Shipment("Mining drills", 30, MARS));
        hauler.load(2, new Shipment("Water ice", 55, EARTH));
        hauler.load(4, new Shipment("Habitat panels", 20, EUROPA));

        var courier = new PriorityCargoBay();
        courier.load(2, new Shipment("Survey drones", 3, MARS));
        courier.load(1, new Shipment("Medical supplies", 2, EUROPA));
        courier.load(1, new Shipment("Lab samples", 1, EARTH));

        var printer = new ManifestPrinter(System.out::println);
        printer.print("Hauler", hauler);
        printer.print("Courier Swift", courier);
    }
}
