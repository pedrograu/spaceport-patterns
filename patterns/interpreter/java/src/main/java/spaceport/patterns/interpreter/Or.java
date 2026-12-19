package spaceport.patterns.interpreter;

public record Or(Expression left, Expression right) implements Expression {

    @Override
    public boolean interpret(TelemetryReading reading) {
        return left.interpret(reading) || right.interpret(reading);
    }
}
