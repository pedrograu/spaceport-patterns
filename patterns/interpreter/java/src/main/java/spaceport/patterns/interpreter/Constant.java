package spaceport.patterns.interpreter;

public record Constant(int number) implements Value {

    @Override
    public int interpret(TelemetryReading reading) {
        return number;
    }
}
