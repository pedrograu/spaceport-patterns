package spaceport.patterns.interpreter;

public record GreaterThan(Value left, Value right) implements Expression {

    @Override
    public boolean interpret(TelemetryReading reading) {
        return left.interpret(reading) > right.interpret(reading);
    }
}
