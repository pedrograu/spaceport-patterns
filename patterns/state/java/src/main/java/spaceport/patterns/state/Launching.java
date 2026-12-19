package spaceport.patterns.state;

public final class Launching implements ShipState {

    @Override
    public String status() {
        return "launching";
    }

    @Override
    public ShipState reachOrbit(Ship ship) {
        return new InOrbit();
    }
}
