package spaceport.patterns.adapter;

@FunctionalInterface
public interface TelemetrySource {

    TelemetryReading reading();
}
