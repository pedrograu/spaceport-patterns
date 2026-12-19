package spaceport.patterns.state;

final class ShipFixtures {

    private ShipFixtures() {
    }

    static Ship anyShip() {
        return aShip("any-ship");
    }

    static Ship aShip(String name) {
        return new Ship(name);
    }
}
