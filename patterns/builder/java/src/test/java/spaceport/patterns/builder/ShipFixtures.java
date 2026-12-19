package spaceport.patterns.builder;

final class ShipFixtures {

    private ShipFixtures() {
    }

    static Ship.Builder aShip() {
        return Ship.builder().name("any-ship");
    }
}
