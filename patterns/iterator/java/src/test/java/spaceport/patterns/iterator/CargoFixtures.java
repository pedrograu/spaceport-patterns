package spaceport.patterns.iterator;

import java.util.List;

final class CargoFixtures {

    private CargoFixtures() {
    }

    static Shipment anyShipment() {
        return aShipment().build();
    }

    static ShipmentBuilder aShipment() {
        return new ShipmentBuilder();
    }

    static SlottedCargoBay aSlottedCargoBayHolding(List<Shipment> shipments) {
        var bay = new SlottedCargoBay(shipments.size() * 2 + 1);
        for (var i = 0; i < shipments.size(); i++) {
            bay.load(i * 2 + 1, shipments.get(i));
        }
        return bay;
    }

    static PriorityCargoBay aPriorityCargoBayHolding(List<Shipment> shipments) {
        var bay = new PriorityCargoBay();
        for (var i = 0; i < shipments.size(); i++) {
            bay.load(i % 2 + 1, shipments.get(i));
        }
        return bay;
    }

    static final class ShipmentBuilder {

        private String name = "any-shipment";
        private int weightTonnes = 10;
        private Place destination = Place.MARS;

        ShipmentBuilder name(String name) {
            this.name = name;
            return this;
        }

        ShipmentBuilder weightTonnes(int weightTonnes) {
            this.weightTonnes = weightTonnes;
            return this;
        }

        ShipmentBuilder destination(Place destination) {
            this.destination = destination;
            return this;
        }

        Shipment build() {
            return new Shipment(name, weightTonnes, destination);
        }
    }
}
