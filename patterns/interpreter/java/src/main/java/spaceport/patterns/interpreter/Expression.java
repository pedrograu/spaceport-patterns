package spaceport.patterns.interpreter;

@FunctionalInterface
public interface Expression {

    boolean interpret(TelemetryReading reading);
}
