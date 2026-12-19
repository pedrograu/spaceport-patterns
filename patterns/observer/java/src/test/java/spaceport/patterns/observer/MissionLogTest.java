package spaceport.patterns.observer;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.observer.TelemetryFixtures.aReading;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MissionLogTest {

    private final List<String> screen = new ArrayList<>();
    private final TelemetryListener underTest = new MissionLog(screen::add);

    @Test
    void recordsEveryValueOfTheReading() {
        underTest.onReading(aReading().ship("Swift").fuelPercent(79).hullKelvin(1180).build());

        assertThat(screen).containsExactly("Mission log | Swift: fuel 79%, hull 1180 K");
    }
}
