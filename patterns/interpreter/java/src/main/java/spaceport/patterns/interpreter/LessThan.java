package spaceport.patterns.interpreter;

public record LessThan(Value left, Value right) implements Expression {

    @Override
    public boolean interpret(TelemetryReading reading) {
        return left.interpret(reading) < right.interpret(reading);
    }
}
