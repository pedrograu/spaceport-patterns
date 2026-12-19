package spaceport.patterns.observer;

import java.util.function.Consumer;

public final class HullTemperatureAlarm implements TelemetryListener {

    private final int thresholdKelvin;
    private final Consumer<String> screen;

    public HullTemperatureAlarm(int thresholdKelvin, Consumer<String> screen) {
        this.thresholdKelvin = thresholdKelvin;
        this.screen = screen;
    }

    @Override
    public void onReading(TelemetryReading reading) {
        if (reading.hullKelvin() > thresholdKelvin) {
            screen.accept("Hull alarm  | %s: hull at %d K, above %d K!"
                    .formatted(reading.ship(), reading.hullKelvin(), thresholdKelvin));
        }
    }
}
