package spaceport.patterns.memento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.memento.NavigationFixtures.aNavigationComputer;
import static spaceport.patterns.memento.NavigationFixtures.anyNavigationComputer;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class NavigationComputerTest {

    @Nested
    class WhenCorrectingCourse {

        @Test
        void turnsToTheNewHeadingAndBurnsTheFuel() {
            var underTest = aNavigationComputer().position("Luna orbit").heading(90).fuel(120).build();

            underTest.correctCourse(135, 50);

            assertThat(underTest.status()).isEqualTo("Luna orbit, heading 135, fuel 70 t");
        }
    }

    @Nested
    class WhenRestoring {

        @Test
        void returnsToTheSavedCourse() {
            var underTest = aNavigationComputer().position("Luna orbit").heading(90).fuel(120).build();
            var snapshot = underTest.save();
            underTest.correctCourse(135, 50);

            underTest.restore(snapshot);

            assertThat(underTest.status()).isEqualTo("Luna orbit, heading 090, fuel 120 t");
        }

        @Test
        void keepsTheSnapshotUnchangedByLaterCorrections() {
            var underTest = aNavigationComputer().position("Luna orbit").heading(90).fuel(120).build();
            var snapshot = underTest.save();
            underTest.correctCourse(135, 50);
            underTest.restore(snapshot);
            underTest.correctCourse(200, 30);

            underTest.restore(snapshot);

            assertThat(underTest.status()).isEqualTo("Luna orbit, heading 090, fuel 120 t");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAHeadingOutsideTheCompass() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aNavigationComputer().heading(360).build())
                    .withMessage("Heading must be between 0 and 359, was 360");
        }

        @Test
        void rejectsNegativeFuel() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aNavigationComputer().fuel(-5).build())
                    .withMessage("Fuel cannot be negative, was -5 t");
        }

        @Test
        void rejectsABurnThatUsesNoFuel() {
            var underTest = anyNavigationComputer();

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.correctCourse(135, 0))
                    .withMessage("A burn must use at least 1 t of fuel, was 0 t");
        }

        @Test
        void rejectsABurnLargerThanTheFuelLeft() {
            var underTest = aNavigationComputer().fuel(70).build();

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.correctCourse(135, 90))
                    .withMessage("Not enough fuel for a 90 t burn: 70 t left");
        }

        @Test
        void keepsTheCourseWhenACorrectionIsRejected() {
            var underTest = aNavigationComputer().position("Luna orbit").heading(90).fuel(70).build();

            assertThatIllegalArgumentException().isThrownBy(() -> underTest.correctCourse(135, 90));

            assertThat(underTest.status()).isEqualTo("Luna orbit, heading 090, fuel 70 t");
        }
    }
}
