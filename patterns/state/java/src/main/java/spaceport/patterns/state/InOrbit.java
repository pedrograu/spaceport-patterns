package spaceport.patterns.state;

public final class InOrbit implements ShipState {

    @Override
    public String status() {
        return "in orbit";
    }

    @Override
    public ShipState beginLanding(Ship ship) {
        return new Landing();
    }
}
