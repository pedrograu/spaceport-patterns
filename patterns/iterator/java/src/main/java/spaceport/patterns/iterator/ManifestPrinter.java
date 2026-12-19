package spaceport.patterns.iterator;

import java.util.function.Consumer;

public final class ManifestPrinter {

    private final Consumer<String> screen;

    public ManifestPrinter(Consumer<String> screen) {
        this.screen = screen;
    }

    public void print(String ship, Iterable<Shipment> cargo) {
        screen.accept(ship + " manifest:");
        var empty = true;
        for (var shipment : cargo) {
            screen.accept("  %-16s %3d t -> %s"
                    .formatted(shipment.name(), shipment.weightTonnes(), shipment.destination()));
            empty = false;
        }
        if (empty) {
            screen.accept("  (empty)");
        }
    }
}
