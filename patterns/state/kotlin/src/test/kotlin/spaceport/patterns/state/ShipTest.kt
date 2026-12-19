package spaceport.patterns.state

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.assertj.core.api.Assertions.catchThrowable
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipTest {

    @Nested
    inner class WhenNew {

        @Test
        fun `is docked`() {
            val underTest = anyShip()

            assertThat(underTest.status).isEqualTo("docked")
        }
    }

    @Nested
    inner class OnAnAllowedAction {

        @Test
        fun `moves to the next state`() {
            val underTest = anyShip()

            underTest.launch()

            assertThat(underTest.status).isEqualTo("launching")
        }

        @Test
        fun `returns to dock after a full lifecycle`() {
            val underTest = anyShip()

            underTest.launch()
            underTest.reachOrbit()
            underTest.beginLanding()
            underTest.touchDown()

            assertThat(underTest.status).isEqualTo("docked")
        }
    }

    @Nested
    inner class OnARejectedAction {

        @Test
        fun `explains why`() {
            val underTest = aShip(name = "Swift")

            assertThatIllegalStateException()
                .isThrownBy { underTest.beginLanding() }
                .withMessage("Swift cannot begin landing: it is docked")
        }

        @Test
        fun `stays in the same state`() {
            val underTest = anyShip()

            catchThrowable { underTest.touchDown() }

            assertThat(underTest.status).isEqualTo("docked")
        }
    }
}
