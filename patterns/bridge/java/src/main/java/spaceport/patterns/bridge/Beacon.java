package spaceport.patterns.bridge;

public abstract class Beacon {

    private final String ship;
    private Transmitter transmitter;

    protected Beacon(String ship, Transmitter transmitter) {
        if (ship.isBlank()) {
            throw new IllegalArgumentException("A beacon needs a ship name");
        }
        this.ship = ship;
        this.transmitter = transmitter;
    }

    public final void switchTo(Transmitter transmitter) {
        this.transmitter = transmitter;
    }

    public final void broadcast() {
        transmitter.send(message());
    }

    protected final String ship() {
        return ship;
    }

    protected abstract String message();
}
