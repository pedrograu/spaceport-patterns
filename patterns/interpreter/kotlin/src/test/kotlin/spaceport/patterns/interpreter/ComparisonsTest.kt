package spaceport.patterns.interpreter

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ComparisonsTest {

    @Nested
    inner class LessThanComparison {

        @Test
        fun `holds when the left value is smaller`() {
            val underTest = LessThan(Constant(15), Constant(20))

            assertThat(underTest.interpret(anyReading())).isTrue()
        }

        @Test
        fun `fails when the values are equal`() {
            val underTest = LessThan(Constant(20), Constant(20))

            assertThat(underTest.interpret(anyReading())).isFalse()
        }

        @Test
        fun `fails when the left value is larger`() {
            val underTest = LessThan(Constant(25), Constant(20))

            assertThat(underTest.interpret(anyReading())).isFalse()
        }
    }

    @Nested
    inner class GreaterThanComparison {

        @Test
        fun `holds when the left value is larger`() {
            val underTest = GreaterThan(Constant(1180), Constant(1000))

            assertThat(underTest.interpret(anyReading())).isTrue()
        }

        @Test
        fun `fails when the values are equal`() {
            val underTest = GreaterThan(Constant(1000), Constant(1000))

            assertThat(underTest.interpret(anyReading())).isFalse()
        }

        @Test
        fun `fails when the left value is smaller`() {
            val underTest = GreaterThan(Constant(640), Constant(1000))

            assertThat(underTest.interpret(anyReading())).isFalse()
        }
    }
}
