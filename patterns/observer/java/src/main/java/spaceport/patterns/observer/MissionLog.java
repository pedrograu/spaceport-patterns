package spaceport.patterns.observer;

import java.util.function.Consumer;

public final class MissionLog implements TelemetryListener {

    private final Consumer<String> screen;

    public MissionLog(Consumer<String> screen) {
        this.screen = screen;
    }

    @Override
    public void onReading(TelemetryReading reading) {
        screen.accept("Mission log | %s: fuel %d%%, hull %d K"
                .formatted(reading.ship(), reading.fuelPercent(), reading.hullKelvin()));
    }
}
