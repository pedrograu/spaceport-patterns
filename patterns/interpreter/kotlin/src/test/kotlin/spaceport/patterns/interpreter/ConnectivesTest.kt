package spaceport.patterns.interpreter

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ConnectivesTest {

    @Nested
    inner class AndConnective {

        @Test
        fun `holds when both sides hold`() {
            val underTest = And(always, always)

            assertThat(underTest.interpret(anyReading())).isTrue()
        }

        @Test
        fun `fails when the left side fails`() {
            val underTest = And(never, always)

            assertThat(underTest.interpret(anyReading())).isFalse()
        }

        @Test
        fun `fails when the right side fails`() {
            val underTest = And(always, never)

            assertThat(underTest.interpret(anyReading())).isFalse()
        }

        @Test
        fun `is built by the infix and`() {
            assertThat(always and never).isEqualTo(And(always, never))
        }
    }

    @Nested
    inner class OrConnective {

        @Test
        fun `holds when the left side holds`() {
            val underTest = Or(always, never)

            assertThat(underTest.interpret(anyReading())).isTrue()
        }

        @Test
        fun `holds when the right side holds`() {
            val underTest = Or(never, always)

            assertThat(underTest.interpret(anyReading())).isTrue()
        }

        @Test
        fun `fails when neither side holds`() {
            val underTest = Or(never, never)

            assertThat(underTest.interpret(anyReading())).isFalse()
        }

        @Test
        fun `is built by the infix or`() {
            assertThat(always or never).isEqualTo(Or(always, never))
        }
    }
}
