package spaceport.patterns.interpreter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.interpreter.TelemetryFixtures.aReading;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class RuleParserTest {

    private final RuleParser underTest = new RuleParser();

    @Nested
    class OnSuccess {

        @Test
        void parsesALessThanComparison() {
            assertThat(underTest.parse("fuel < 20")).isEqualTo(new LessThan(new Fuel(), new Constant(20)));
        }

        @Test
        void parsesAGreaterThanComparison() {
            assertThat(underTest.parse("hull > 1000")).isEqualTo(new GreaterThan(new Hull(), new Constant(1000)));
        }

        @Test
        void joinsComparisonsWithAnd() {
            assertThat(underTest.parse("fuel < 50 and hull > 800")).isEqualTo(new And(
                    new LessThan(new Fuel(), new Constant(50)),
                    new GreaterThan(new Hull(), new Constant(800))));
        }

        @Test
        void joinsComparisonsWithOr() {
            assertThat(underTest.parse("fuel < 20 or hull > 1000")).isEqualTo(new Or(
                    new LessThan(new Fuel(), new Constant(20)),
                    new GreaterThan(new Hull(), new Constant(1000))));
        }

        @Test
        void groupsConnectivesFromLeftToRight() {
            assertThat(underTest.parse("fuel < 20 or fuel > 90 and hull > 1000")).isEqualTo(new And(
                    new Or(
                            new LessThan(new Fuel(), new Constant(20)),
                            new GreaterThan(new Fuel(), new Constant(90))),
                    new GreaterThan(new Hull(), new Constant(1000))));
        }

        @Test
        void ignoresExtraSpaces() {
            assertThat(underTest.parse("  fuel   <  20 ")).isEqualTo(new LessThan(new Fuel(), new Constant(20)));
        }

        @Test
        void buildsARuleThatInterpretsAReading() {
            var rule = underTest.parse("fuel < 20 or hull > 1000");

            assertThat(rule.interpret(aReading().fuelPercent(80).hullKelvin(1180).build())).isTrue();
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAnEmptyRule() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.parse("   "))
                    .withMessage("Rule is empty");
        }

        @Test
        void rejectsAnUnknownVariable() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.parse("speed > 10"))
                    .withMessage("Unknown variable 'speed'");
        }

        @Test
        void rejectsAMissingComparison() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.parse("fuel"))
                    .withMessage("Expected '<' or '>' after 'fuel'");
        }

        @Test
        void rejectsAnUnknownComparison() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.parse("fuel = 20"))
                    .withMessage("Expected '<' or '>' but found '='");
        }

        @Test
        void rejectsAMissingNumber() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.parse("fuel <"))
                    .withMessage("Expected a number after '<'");
        }

        @Test
        void rejectsAWordInPlaceOfANumber() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.parse("fuel < low"))
                    .withMessage("Expected a number but found 'low'");
        }

        @Test
        void rejectsADanglingConnective() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.parse("fuel < 20 and"))
                    .withMessage("Expected a variable after 'and'");
        }

        @Test
        void rejectsAnUnknownConnective() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.parse("fuel < 20 xor hull > 1000"))
                    .withMessage("Expected 'and' or 'or' but found 'xor'");
        }
    }
}
