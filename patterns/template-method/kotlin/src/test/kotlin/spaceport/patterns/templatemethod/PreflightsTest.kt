package spaceport.patterns.templatemethod

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PreflightsTest {

    @Nested
    inner class Hauler {

        private val steps = mutableListOf<String>()
        private val underTest = HaulerPreflight { steps += it }

        @Test
        fun `straps down bulk cargo`() {
            underTest.run()

            assertThat(steps).contains("Hauler: bulk cargo strapped down")
        }

        @Test
        fun `briefs the crew`() {
            underTest.run()

            assertThat(steps).contains("Hauler: crew briefed")
        }
    }

    @Nested
    inner class Courier {

        private val steps = mutableListOf<String>()
        private val underTest = CourierPreflight { steps += it }

        @Test
        fun `locks valuables in the safe`() {
            underTest.run()

            assertThat(steps).contains("Courier: valuables locked in the safe")
        }

        @Test
        fun `briefs the crew`() {
            underTest.run()

            assertThat(steps).contains("Courier: crew briefed")
        }
    }

    @Nested
    inner class Probe {

        private val steps = mutableListOf<String>()
        private val underTest = ProbePreflight { steps += it }

        @Test
        fun `stows its instruments`() {
            underTest.run()

            assertThat(steps).contains("Probe: instruments stowed")
        }

        @Test
        fun `has no crew to brief`() {
            underTest.run()

            assertThat(steps).doesNotContain("Probe: crew briefed")
        }
    }
}
