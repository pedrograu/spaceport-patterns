package spaceport.patterns.mediator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static spaceport.patterns.mediator.DockingFixtures.aPad;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DockingPadTest {

    private final DockingPad underTest = aPad("Pad 1");

    @Nested
    class OnSuccess {

        @Test
        void startsFree() {
            assertThat(underTest.isFree()).isTrue();
        }

        @Test
        void isNotFreeOnceOccupied() {
            underTest.occupy();

            assertThat(underTest.isFree()).isFalse();
        }

        @Test
        void isFreeAgainOnceReleased() {
            underTest.occupy();

            underTest.release();

            assertThat(underTest.isFree()).isTrue();
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsOccupyingAnOccupiedPad() {
            underTest.occupy();

            assertThatIllegalStateException()
                    .isThrownBy(underTest::occupy)
                    .withMessage("Pad 1 is already occupied");
        }

        @Test
        void rejectsReleasingAFreePad() {
            assertThatIllegalStateException()
                    .isThrownBy(underTest::release)
                    .withMessage("Pad 1 is not occupied");
        }
    }
}
