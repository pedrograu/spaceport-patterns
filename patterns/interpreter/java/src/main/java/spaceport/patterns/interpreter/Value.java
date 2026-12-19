package spaceport.patterns.interpreter;

@FunctionalInterface
public interface Value {

    int interpret(TelemetryReading reading);
}
