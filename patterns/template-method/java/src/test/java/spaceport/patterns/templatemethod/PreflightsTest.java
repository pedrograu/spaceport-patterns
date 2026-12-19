package spaceport.patterns.templatemethod;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PreflightsTest {

    @Nested
    class Hauler {

        private final List<String> steps = new ArrayList<>();
        private final PreflightChecklist underTest = new HaulerPreflight(steps::add);

        @Test
        void strapsDownBulkCargo() {
            underTest.run();

            assertThat(steps).contains("Hauler: bulk cargo strapped down");
        }

        @Test
        void briefsTheCrew() {
            underTest.run();

            assertThat(steps).contains("Hauler: crew briefed");
        }
    }

    @Nested
    class Courier {

        private final List<String> steps = new ArrayList<>();
        private final PreflightChecklist underTest = new CourierPreflight(steps::add);

        @Test
        void locksValuablesInTheSafe() {
            underTest.run();

            assertThat(steps).contains("Courier: valuables locked in the safe");
        }

        @Test
        void briefsTheCrew() {
            underTest.run();

            assertThat(steps).contains("Courier: crew briefed");
        }
    }

    @Nested
    class Probe {

        private final List<String> steps = new ArrayList<>();
        private final PreflightChecklist underTest = new ProbePreflight(steps::add);

        @Test
        void stowsItsInstruments() {
            underTest.run();

            assertThat(steps).contains("Probe: instruments stowed");
        }

        @Test
        void hasNoCrewToBrief() {
            underTest.run();

            assertThat(steps).doesNotContain("Probe: crew briefed");
        }
    }
}
