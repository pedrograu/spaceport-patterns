package spaceport.patterns.observer;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.observer.TelemetryFixtures.aReading;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FuelGaugeTest {

    private final List<String> screen = new ArrayList<>();
    private final TelemetryListener underTest = new FuelGauge(screen::add);

    @Test
    void showsTheFuelLevelOfTheShip() {
        underTest.onReading(aReading().ship("Swift").fuelPercent(82).build());

        assertThat(screen).containsExactly("Fuel gauge  | Swift: 82% fuel");
    }
}
