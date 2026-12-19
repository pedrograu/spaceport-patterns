package spaceport.patterns.memento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static spaceport.patterns.memento.NavigationFixtures.aNavigationComputer;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class FlightRecorderTest {

    private final List<String> log = new ArrayList<>();
    private final NavigationComputer computer =
            aNavigationComputer().position("Luna orbit").heading(90).fuel(120).build();
    private final FlightRecorder underTest = new FlightRecorder(computer, log::add);

    @Nested
    class WhenSaving {

        @Test
        void logsTheSave() {
            underTest.save();

            assertThat(log).containsExactly("Recorder: course saved");
        }
    }

    @Nested
    class WhenRestoring {

        @Test
        void restoresTheSavedCourse() {
            underTest.save();
            computer.correctCourse(135, 50);

            underTest.restoreLast();

            assertThat(computer.status()).isEqualTo("Luna orbit, heading 090, fuel 120 t");
        }

        @Test
        void restoresCoursesFromNewestToOldest() {
            underTest.save();
            computer.correctCourse(135, 50);
            underTest.save();
            computer.correctCourse(200, 30);

            underTest.restoreLast();
            var afterFirstRestore = computer.status();
            underTest.restoreLast();

            assertThat(List.of(afterFirstRestore, computer.status())).containsExactly(
                    "Luna orbit, heading 135, fuel 70 t",
                    "Luna orbit, heading 090, fuel 120 t");
        }

        @Test
        void logsTheRestore() {
            underTest.save();
            log.clear();

            underTest.restoreLast();

            assertThat(log).containsExactly("Recorder: course restored");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsARestoreBeforeAnySave() {
            assertThatIllegalStateException()
                    .isThrownBy(underTest::restoreLast)
                    .withMessage("No saved course to restore");
        }

        @Test
        void rejectsARestoreOnceEverySnapshotIsUsed() {
            underTest.save();
            underTest.restoreLast();

            assertThatIllegalStateException()
                    .isThrownBy(underTest::restoreLast)
                    .withMessage("No saved course to restore");
        }
    }
}
