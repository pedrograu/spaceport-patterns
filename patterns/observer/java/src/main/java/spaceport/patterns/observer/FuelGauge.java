package spaceport.patterns.observer;

import java.util.function.Consumer;

public final class FuelGauge implements TelemetryListener {

    private final Consumer<String> screen;

    public FuelGauge(Consumer<String> screen) {
        this.screen = screen;
    }

    @Override
    public void onReading(TelemetryReading reading) {
        screen.accept("Fuel gauge  | %s: %d%% fuel".formatted(reading.ship(), reading.fuelPercent()));
    }
}
