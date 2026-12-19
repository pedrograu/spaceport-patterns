package spaceport.patterns.templatemethod;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.templatemethod.PreflightFixtures.aChecklist;
import static spaceport.patterns.templatemethod.PreflightFixtures.anyChecklist;

import java.util.ArrayList;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PreflightChecklistTest {

    @Nested
    class WithACrew {

        @Test
        void runsEveryStepInOrder() {
            var steps = new ArrayList<String>();
            var underTest = aChecklist("Tug", "tow cable coiled", true, steps::add);

            underTest.run();

            assertThat(steps).containsExactly(
                    "Tug: hull sealed",
                    "Tug: fuel tanks full",
                    "Tug: tow cable coiled",
                    "Tug: crew briefed",
                    "Tug: cleared for launch");
        }

        @Test
        void briefsTheCrewByDefault() {
            var steps = new ArrayList<String>();
            var underTest = anyChecklist(steps::add);

            underTest.run();

            assertThat(steps).contains("any-ship: crew briefed");
        }
    }

    @Nested
    class WithoutACrew {

        @Test
        void skipsTheCrewBriefing() {
            var steps = new ArrayList<String>();
            var underTest = aChecklist("Tug", "tow cable coiled", false, steps::add);

            underTest.run();

            assertThat(steps).containsExactly(
                    "Tug: hull sealed",
                    "Tug: fuel tanks full",
                    "Tug: tow cable coiled",
                    "Tug: cleared for launch");
        }
    }

    @Nested
    class OnEveryRun {

        @Test
        void repeatsTheWholeChecklist() {
            var steps = new ArrayList<String>();
            var underTest = anyChecklist(steps::add);

            underTest.run();
            underTest.run();

            assertThat(steps).hasSize(10);
        }
    }
}
