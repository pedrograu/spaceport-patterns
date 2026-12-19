package spaceport.patterns.facade;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SubsystemsTest {

    private final List<String> screen = new ArrayList<>();

    @Nested
    class FuelSystemOnItsOwn {

        private final FuelSystem underTest = new FuelSystem(screen::add);

        @Test
        void fillsTheTanks() {
            underTest.fill("Swift");

            assertThat(screen).containsExactly("Fuel system     | Swift: tanks filled");
        }

        @Test
        void drainsTheTanks() {
            underTest.drain("Swift");

            assertThat(screen).containsExactly("Fuel system     | Swift: tanks drained");
        }
    }

    @Nested
    class CommsOnItsOwn {

        private final Comms underTest = new Comms(screen::add);

        @Test
        void checksTheLinkToLaunchControl() {
            underTest.checkLink("Swift");

            assertThat(screen).containsExactly("Comms           | Swift: link to launch control checked");
        }
    }

    @Nested
    class FlightComputerOnItsOwn {

        private final FlightComputer underTest = new FlightComputer(screen::add);

        @Test
        void loadsTheCourse() {
            underTest.loadCourse("Swift");

            assertThat(screen).containsExactly("Flight computer | Swift: course loaded");
        }

        @Test
        void ignitesTheEngines() {
            underTest.ignite("Swift");

            assertThat(screen).containsExactly("Flight computer | Swift: engines ignited");
        }

        @Test
        void shutsDownTheEngines() {
            underTest.shutDown("Swift");

            assertThat(screen).containsExactly("Flight computer | Swift: engines shut down");
        }
    }

    @Nested
    class DockingClampsOnTheirOwn {

        private final DockingClamps underTest = new DockingClamps(screen::add);

        @Test
        void releasesTheShip() {
            underTest.release("Swift");

            assertThat(screen).containsExactly("Docking clamps  | Swift: released");
        }

        @Test
        void locksTheShip() {
            underTest.lock("Swift");

            assertThat(screen).containsExactly("Docking clamps  | Swift: locked");
        }
    }
}
