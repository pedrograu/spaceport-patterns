package spaceport.patterns.interpreter;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.interpreter.TelemetryFixtures.anyReading;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ComparisonsTest {

    @Nested
    class LessThanComparison {

        @Test
        void holdsWhenTheLeftValueIsSmaller() {
            var underTest = new LessThan(new Constant(15), new Constant(20));

            assertThat(underTest.interpret(anyReading())).isTrue();
        }

        @Test
        void failsWhenTheValuesAreEqual() {
            var underTest = new LessThan(new Constant(20), new Constant(20));

            assertThat(underTest.interpret(anyReading())).isFalse();
        }

        @Test
        void failsWhenTheLeftValueIsLarger() {
            var underTest = new LessThan(new Constant(25), new Constant(20));

            assertThat(underTest.interpret(anyReading())).isFalse();
        }
    }

    @Nested
    class GreaterThanComparison {

        @Test
        void holdsWhenTheLeftValueIsLarger() {
            var underTest = new GreaterThan(new Constant(1180), new Constant(1000));

            assertThat(underTest.interpret(anyReading())).isTrue();
        }

        @Test
        void failsWhenTheValuesAreEqual() {
            var underTest = new GreaterThan(new Constant(1000), new Constant(1000));

            assertThat(underTest.interpret(anyReading())).isFalse();
        }

        @Test
        void failsWhenTheLeftValueIsSmaller() {
            var underTest = new GreaterThan(new Constant(640), new Constant(1000));

            assertThat(underTest.interpret(anyReading())).isFalse();
        }
    }
}
