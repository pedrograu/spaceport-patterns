package spaceport.patterns.singleton;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class MissionClockTest {

    private final MissionClock underTest = MissionClock.INSTANCE;

    @Nested
    class OnSuccess {

        @Test
        void addsTheAdvanceToTheElapsedTime() {
            var before = underTest.elapsedSeconds();

            underTest.advance(30);

            assertThat(underTest.elapsedSeconds()).isEqualTo(before + 30);
        }

        @Test
        void readsTheElapsedTimeAsMissionTime() {
            underTest.advance(15);

            assertThat(underTest.reading()).isEqualTo("T+" + underTest.elapsedSeconds() + " s");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsANegativeAdvance() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.advance(-1))
                    .withMessage("The mission clock cannot run backwards");
        }

        @Test
        void keepsTheElapsedTimeAfterARejectedAdvance() {
            var before = underTest.elapsedSeconds();

            assertThatIllegalArgumentException().isThrownBy(() -> underTest.advance(-1));

            assertThat(underTest.elapsedSeconds()).isEqualTo(before);
        }
    }
}
