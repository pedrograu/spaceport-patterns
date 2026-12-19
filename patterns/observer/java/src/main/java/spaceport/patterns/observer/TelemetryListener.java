package spaceport.patterns.observer;

@FunctionalInterface
public interface TelemetryListener {

    void onReading(TelemetryReading reading);
}
