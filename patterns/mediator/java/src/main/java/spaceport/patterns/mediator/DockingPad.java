package spaceport.patterns.mediator;

public final class DockingPad {

    private final String name;
    private boolean occupied;

    public DockingPad(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    public boolean isFree() {
        return !occupied;
    }

    public void occupy() {
        if (occupied) {
            throw new IllegalStateException(name + " is already occupied");
        }
        occupied = true;
    }

    public void release() {
        if (!occupied) {
            throw new IllegalStateException(name + " is not occupied");
        }
        occupied = false;
    }
}
