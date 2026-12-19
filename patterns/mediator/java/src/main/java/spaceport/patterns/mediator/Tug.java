package spaceport.patterns.mediator;

public final class Tug {

    private final String name;
    private boolean busy;

    public Tug(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    public boolean isFree() {
        return !busy;
    }

    public void assign() {
        if (busy) {
            throw new IllegalStateException(name + " is already busy");
        }
        busy = true;
    }

    public void release() {
        if (!busy) {
            throw new IllegalStateException(name + " is not busy");
        }
        busy = false;
    }
}
