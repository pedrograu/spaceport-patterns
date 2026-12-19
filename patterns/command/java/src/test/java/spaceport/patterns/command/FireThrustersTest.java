package spaceport.patterns.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class FireThrustersTest {

    private final Thrusters thrusters = new Thrusters();

    @Nested
    class OnSuccess {

        private final FireThrusters underTest = new FireThrusters(thrusters, 10);

        @Test
        void gainsOneMetrePerSecondForEachSecondOfBurn() {
            underTest.execute();

            assertThat(thrusters.speed()).isEqualTo(10);
        }

        @Test
        void undoesTheBurnWithAReverseBurnOfTheSameLength() {
            thrusters.fire(5);
            underTest.execute();

            underTest.undo();

            assertThat(thrusters.speed()).isEqualTo(5);
        }

        @Test
        void describesTheLengthOfTheBurn() {
            assertThat(underTest.description()).isEqualTo("Fire thrusters for 10 s");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsABurnShorterThanOneSecond() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new FireThrusters(thrusters, 0))
                    .withMessage("A burn must last at least 1 s");
        }
    }
}
