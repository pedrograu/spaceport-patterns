package spaceport.patterns.observer;

import java.util.ArrayList;
import java.util.List;

public final class TelemetryFeed {

    private final List<TelemetryListener> listeners = new ArrayList<>();

    public void subscribe(TelemetryListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(TelemetryListener listener) {
        listeners.remove(listener);
    }

    public void publish(TelemetryReading reading) {
        for (var listener : List.copyOf(listeners)) {
            listener.onReading(reading);
        }
    }
}
