package spaceport.patterns.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.facade.LaunchFixtures.aLaunchSequence;
import static spaceport.patterns.facade.LaunchFixtures.anyShip;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class LaunchSequenceTest {

    private final List<String> screen = new ArrayList<>();
    private final LaunchSequence underTest = aLaunchSequence(screen::add);

    @Nested
    class WhenLaunching {

        @Test
        void runsTheLaunchStepsInOrder() {
            underTest.launch("Swift");

            assertThat(screen).containsExactly(
                    "Fuel system     | Swift: tanks filled",
                    "Comms           | Swift: link to launch control checked",
                    "Flight computer | Swift: course loaded",
                    "Docking clamps  | Swift: released",
                    "Flight computer | Swift: engines ignited");
        }

        @Test
        void appliesEveryStepToTheGivenShip() {
            underTest.launch(anyShip());

            assertThat(screen).hasSize(5).allMatch(line -> line.contains("| any-ship: "));
        }
    }

    @Nested
    class WhenAborting {

        @Test
        void runsTheAbortStepsInOrder() {
            underTest.abort("Swift");

            assertThat(screen).containsExactly(
                    "Flight computer | Swift: engines shut down",
                    "Docking clamps  | Swift: locked",
                    "Fuel system     | Swift: tanks drained");
        }

        @Test
        void appliesEveryStepToTheGivenShip() {
            underTest.abort(anyShip());

            assertThat(screen).hasSize(3).allMatch(line -> line.contains("| any-ship: "));
        }
    }
}
