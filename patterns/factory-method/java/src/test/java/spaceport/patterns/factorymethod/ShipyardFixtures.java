package spaceport.patterns.factorymethod;

import java.util.function.Consumer;

final class ShipyardFixtures {

    private ShipyardFixtures() {
    }

    static Ship anyShip() {
        return aShip("any-ship", "any-feature");
    }

    static Ship aShip(String name, String feature) {
        return new Ship() {

            @Override
            public String name() {
                return name;
            }

            @Override
            public String feature() {
                return feature;
            }
        };
    }

    static Shipyard aShipyard(String name, Ship ship, Consumer<String> log) {
        return new Shipyard(name, log) {

            @Override
            protected Ship buildShip() {
                return ship;
            }
        };
    }
}
