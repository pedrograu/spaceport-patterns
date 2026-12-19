package spaceport.patterns.factorymethod

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipyardsTest {

    @Nested
    inner class Mars {

        private val steps = mutableListOf<String>()
        private val underTest = MarsShipyard { steps += it }

        @Test
        fun `delivers a Dust Runner`() {
            assertThat(underTest.deliver()).isInstanceOf(DustRunner::class.java)
        }

        @Test
        fun `tests the ship against dust storms`() {
            underTest.deliver()

            assertThat(steps).contains("Mars shipyard: testing Dust Runner, sealed against dust storms")
        }
    }

    @Nested
    inner class Europa {

        private val steps = mutableListOf<String>()
        private val underTest = EuropaShipyard { steps += it }

        @Test
        fun `delivers an Ice Breaker`() {
            assertThat(underTest.deliver()).isInstanceOf(IceBreaker::class.java)
        }

        @Test
        fun `tests the ship against the ice`() {
            underTest.deliver()

            assertThat(steps).contains("Europa shipyard: testing Ice Breaker, hull heated against the ice")
        }
    }
}
