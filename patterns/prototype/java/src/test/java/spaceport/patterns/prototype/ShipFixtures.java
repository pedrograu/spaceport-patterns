package spaceport.patterns.prototype;

import java.util.List;

final class ShipFixtures {

    private ShipFixtures() {
    }

    static Ship anyShip() {
        return aShip("any-ship");
    }

    static Ship aShip(String name) {
        return new Ship(name, 2, List.of("chemical engine", "life support"));
    }
}
