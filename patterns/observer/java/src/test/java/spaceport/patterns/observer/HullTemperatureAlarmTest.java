package spaceport.patterns.observer;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.observer.TelemetryFixtures.aReading;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class HullTemperatureAlarmTest {

    private final List<String> screen = new ArrayList<>();
    private final TelemetryListener underTest = new HullTemperatureAlarm(1000, screen::add);

    @Nested
    class AboveTheThreshold {

        @Test
        void raisesTheAlarm() {
            underTest.onReading(aReading().ship("Swift").hullKelvin(1180).build());

            assertThat(screen).containsExactly("Hull alarm  | Swift: hull at 1180 K, above 1000 K!");
        }
    }

    @Nested
    class AtOrBelowTheThreshold {

        @Test
        void staysSilentBelowTheThreshold() {
            underTest.onReading(aReading().hullKelvin(640).build());

            assertThat(screen).isEmpty();
        }

        @Test
        void staysSilentAtTheThreshold() {
            underTest.onReading(aReading().hullKelvin(1000).build());

            assertThat(screen).isEmpty();
        }
    }
}
