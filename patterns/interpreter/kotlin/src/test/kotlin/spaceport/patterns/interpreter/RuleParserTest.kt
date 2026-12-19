package spaceport.patterns.interpreter

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class RuleParserTest {

    private val underTest = RuleParser()

    @Nested
    inner class OnSuccess {

        @Test
        fun `parses a less-than comparison`() {
            assertThat(underTest.parse("fuel < 20")).isEqualTo(LessThan(Fuel, Constant(20)))
        }

        @Test
        fun `parses a greater-than comparison`() {
            assertThat(underTest.parse("hull > 1000")).isEqualTo(GreaterThan(Hull, Constant(1000)))
        }

        @Test
        fun `joins comparisons with and`() {
            assertThat(underTest.parse("fuel < 50 and hull > 800"))
                .isEqualTo(LessThan(Fuel, Constant(50)) and GreaterThan(Hull, Constant(800)))
        }

        @Test
        fun `joins comparisons with or`() {
            assertThat(underTest.parse("fuel < 20 or hull > 1000"))
                .isEqualTo(LessThan(Fuel, Constant(20)) or GreaterThan(Hull, Constant(1000)))
        }

        @Test
        fun `groups connectives from left to right`() {
            assertThat(underTest.parse("fuel < 20 or fuel > 90 and hull > 1000")).isEqualTo(
                (LessThan(Fuel, Constant(20)) or GreaterThan(Fuel, Constant(90))) and GreaterThan(Hull, Constant(1000))
            )
        }

        @Test
        fun `ignores extra spaces`() {
            assertThat(underTest.parse("  fuel   <  20 ")).isEqualTo(LessThan(Fuel, Constant(20)))
        }

        @Test
        fun `builds a rule that interprets a reading`() {
            val rule = underTest.parse("fuel < 20 or hull > 1000")

            assertThat(rule.interpret(aReading(fuelPercent = 80, hullKelvin = 1180))).isTrue()
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects an empty rule`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.parse("   ") }
                .withMessage("Rule is empty")
        }

        @Test
        fun `rejects an unknown variable`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.parse("speed > 10") }
                .withMessage("Unknown variable 'speed'")
        }

        @Test
        fun `rejects a missing comparison`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.parse("fuel") }
                .withMessage("Expected '<' or '>' after 'fuel'")
        }

        @Test
        fun `rejects an unknown comparison`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.parse("fuel = 20") }
                .withMessage("Expected '<' or '>' but found '='")
        }

        @Test
        fun `rejects a missing number`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.parse("fuel <") }
                .withMessage("Expected a number after '<'")
        }

        @Test
        fun `rejects a word in place of a number`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.parse("fuel < low") }
                .withMessage("Expected a number but found 'low'")
        }

        @Test
        fun `rejects a dangling connective`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.parse("fuel < 20 and") }
                .withMessage("Expected a variable after 'and'")
        }

        @Test
        fun `rejects an unknown connective`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.parse("fuel < 20 xor hull > 1000") }
                .withMessage("Expected 'and' or 'or' but found 'xor'")
        }
    }
}
