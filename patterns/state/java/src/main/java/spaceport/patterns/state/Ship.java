package spaceport.patterns.state;

public final class Ship {

    private final String name;
    private ShipState state = new Docked();

    public Ship(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    public String status() {
        return state.status();
    }

    public void launch() {
        state = state.launch(this);
    }

    public void reachOrbit() {
        state = state.reachOrbit(this);
    }

    public void beginLanding() {
        state = state.beginLanding(this);
    }

    public void touchDown() {
        state = state.touchDown(this);
    }
}
