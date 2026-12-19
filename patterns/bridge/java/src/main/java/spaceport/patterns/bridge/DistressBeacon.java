package spaceport.patterns.bridge;

public final class DistressBeacon extends Beacon {

    private final String problem;

    public DistressBeacon(String ship, String problem, Transmitter transmitter) {
        super(ship, transmitter);
        if (problem.isBlank()) {
            throw new IllegalArgumentException("A distress beacon needs a problem");
        }
        this.problem = problem;
    }

    @Override
    protected String message() {
        return "MAYDAY " + ship() + ": " + problem;
    }
}
