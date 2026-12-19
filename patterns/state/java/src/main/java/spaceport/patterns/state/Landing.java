package spaceport.patterns.state;

public final class Landing implements ShipState {

    @Override
    public String status() {
        return "landing";
    }

    @Override
    public ShipState touchDown(Ship ship) {
        return new Docked();
    }
}
