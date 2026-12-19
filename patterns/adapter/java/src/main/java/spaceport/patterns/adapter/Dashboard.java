package spaceport.patterns.adapter;

import java.util.List;
import java.util.function.Consumer;

public final class Dashboard {

    private final List<TelemetrySource> sources;
    private final Consumer<String> screen;

    public Dashboard(List<TelemetrySource> sources, Consumer<String> screen) {
        this.sources = List.copyOf(sources);
        this.screen = screen;
    }

    public void refresh() {
        for (var source : sources) {
            var reading = source.reading();
            screen.accept("%-7s | fuel %d%%, hull %d K"
                    .formatted(reading.ship(), reading.fuelPercent(), reading.hullKelvin()));
        }
    }
}
