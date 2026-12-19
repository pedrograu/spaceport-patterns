package spaceport.patterns.mediator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static spaceport.patterns.mediator.DockingFixtures.aTug;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TugTest {

    private final Tug underTest = aTug("Tug 1");

    @Nested
    class OnSuccess {

        @Test
        void startsFree() {
            assertThat(underTest.isFree()).isTrue();
        }

        @Test
        void isNotFreeOnceAssigned() {
            underTest.assign();

            assertThat(underTest.isFree()).isFalse();
        }

        @Test
        void isFreeAgainOnceReleased() {
            underTest.assign();

            underTest.release();

            assertThat(underTest.isFree()).isTrue();
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAssigningABusyTug() {
            underTest.assign();

            assertThatIllegalStateException()
                    .isThrownBy(underTest::assign)
                    .withMessage("Tug 1 is already busy");
        }

        @Test
        void rejectsReleasingAFreeTug() {
            assertThatIllegalStateException()
                    .isThrownBy(underTest::release)
                    .withMessage("Tug 1 is not busy");
        }
    }
}
