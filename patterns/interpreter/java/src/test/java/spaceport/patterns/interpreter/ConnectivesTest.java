package spaceport.patterns.interpreter;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.interpreter.TelemetryFixtures.ALWAYS;
import static spaceport.patterns.interpreter.TelemetryFixtures.NEVER;
import static spaceport.patterns.interpreter.TelemetryFixtures.anyReading;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ConnectivesTest {

    @Nested
    class AndConnective {

        @Test
        void holdsWhenBothSidesHold() {
            var underTest = new And(ALWAYS, ALWAYS);

            assertThat(underTest.interpret(anyReading())).isTrue();
        }

        @Test
        void failsWhenTheLeftSideFails() {
            var underTest = new And(NEVER, ALWAYS);

            assertThat(underTest.interpret(anyReading())).isFalse();
        }

        @Test
        void failsWhenTheRightSideFails() {
            var underTest = new And(ALWAYS, NEVER);

            assertThat(underTest.interpret(anyReading())).isFalse();
        }
    }

    @Nested
    class OrConnective {

        @Test
        void holdsWhenTheLeftSideHolds() {
            var underTest = new Or(ALWAYS, NEVER);

            assertThat(underTest.interpret(anyReading())).isTrue();
        }

        @Test
        void holdsWhenTheRightSideHolds() {
            var underTest = new Or(NEVER, ALWAYS);

            assertThat(underTest.interpret(anyReading())).isTrue();
        }

        @Test
        void failsWhenNeitherSideHolds() {
            var underTest = new Or(NEVER, NEVER);

            assertThat(underTest.interpret(anyReading())).isFalse();
        }
    }
}
