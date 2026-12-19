package spaceport.patterns.state;

public final class Docked implements ShipState {

    @Override
    public String status() {
        return "docked";
    }

    @Override
    public ShipState launch(Ship ship) {
        return new Launching();
    }
}
