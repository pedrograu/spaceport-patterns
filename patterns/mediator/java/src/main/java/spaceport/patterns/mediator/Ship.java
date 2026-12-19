package spaceport.patterns.mediator;

public final class Ship {

    private final String name;
    private final DockingControl control;

    public Ship(String name, DockingControl control) {
        this.name = name;
        this.control = control;
    }

    public String name() {
        return name;
    }

    public void requestDocking() {
        control.requestDocking(this);
    }

    public void depart() {
        control.departed(this);
    }
}
