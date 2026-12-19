package spaceport.patterns.state;

public interface ShipState {

    String status();

    default ShipState launch(Ship ship) {
        throw cannot(ship, "launch");
    }

    default ShipState reachOrbit(Ship ship) {
        throw cannot(ship, "reach orbit");
    }

    default ShipState beginLanding(Ship ship) {
        throw cannot(ship, "begin landing");
    }

    default ShipState touchDown(Ship ship) {
        throw cannot(ship, "touch down");
    }

    private IllegalStateException cannot(Ship ship, String action) {
        return new IllegalStateException(ship.name() + " cannot " + action + ": it is " + status());
    }
}
