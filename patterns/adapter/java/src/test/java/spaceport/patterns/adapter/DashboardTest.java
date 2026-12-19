package spaceport.patterns.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.adapter.TelemetryFixtures.aSource;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DashboardTest {

    @Nested
    class WithSources {

        @Test
        void showsOneLinePerSourceInOrder() {
            var screen = new ArrayList<String>();
            var underTest = new Dashboard(
                    List.of(
                            aSource(new TelemetryReading("Swift", 82, 640)),
                            aSource(new TelemetryReading("Lantern", 40, 210))),
                    screen::add);

            underTest.refresh();

            assertThat(screen).containsExactly(
                    "Swift   | fuel 82%, hull 640 K",
                    "Lantern | fuel 40%, hull 210 K");
        }
    }

    @Nested
    class WithoutSources {

        @Test
        void showsNothing() {
            var screen = new ArrayList<String>();
            var underTest = new Dashboard(List.of(), screen::add);

            underTest.refresh();

            assertThat(screen).isEmpty();
        }
    }
}
