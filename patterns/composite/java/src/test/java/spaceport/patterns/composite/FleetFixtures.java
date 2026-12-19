package spaceport.patterns.composite;

final class FleetFixtures {

    private FleetFixtures() {
    }

    static ShipModule anyModule() {
        return aModule("any-module", 100);
    }

    static ShipModule aModule(String name, int massTonnes) {
        return new ShipModule(name, massTonnes);
    }
}
