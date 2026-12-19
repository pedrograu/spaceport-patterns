package spaceport.patterns.bridge;

public final class PositionBeacon extends Beacon {

    private final String position;

    public PositionBeacon(String ship, String position, Transmitter transmitter) {
        super(ship, transmitter);
        if (position.isBlank()) {
            throw new IllegalArgumentException("A position beacon needs a position");
        }
        this.position = position;
    }

    @Override
    protected String message() {
        return "POSITION " + ship() + ": " + position;
    }
}
