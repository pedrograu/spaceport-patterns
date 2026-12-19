package spaceport.patterns.state

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipStatesTest {

    @Nested
    inner class WhenDocked {

        private val underTest = Docked

        @Test
        fun `launching starts the launch`() {
            assertThat(underTest.launch(anyShip())).isEqualTo(Launching)
        }

        @Test
        fun `cannot reach orbit`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.reachOrbit(aShip(name = "Swift")) }
                .withMessage("Swift cannot reach orbit: it is docked")
        }

        @Test
        fun `cannot begin landing`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.beginLanding(aShip(name = "Swift")) }
                .withMessage("Swift cannot begin landing: it is docked")
        }

        @Test
        fun `cannot touch down`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.touchDown(aShip(name = "Swift")) }
                .withMessage("Swift cannot touch down: it is docked")
        }
    }

    @Nested
    inner class WhenLaunching {

        private val underTest = Launching

        @Test
        fun `reaching orbit puts the ship in orbit`() {
            assertThat(underTest.reachOrbit(anyShip())).isEqualTo(InOrbit)
        }

        @Test
        fun `cannot launch`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.launch(aShip(name = "Swift")) }
                .withMessage("Swift cannot launch: it is launching")
        }

        @Test
        fun `cannot begin landing`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.beginLanding(aShip(name = "Swift")) }
                .withMessage("Swift cannot begin landing: it is launching")
        }

        @Test
        fun `cannot touch down`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.touchDown(aShip(name = "Swift")) }
                .withMessage("Swift cannot touch down: it is launching")
        }
    }

    @Nested
    inner class WhenInOrbit {

        private val underTest = InOrbit

        @Test
        fun `beginning the landing starts the landing`() {
            assertThat(underTest.beginLanding(anyShip())).isEqualTo(Landing)
        }

        @Test
        fun `cannot launch`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.launch(aShip(name = "Swift")) }
                .withMessage("Swift cannot launch: it is in orbit")
        }

        @Test
        fun `cannot reach orbit`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.reachOrbit(aShip(name = "Swift")) }
                .withMessage("Swift cannot reach orbit: it is in orbit")
        }

        @Test
        fun `cannot touch down`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.touchDown(aShip(name = "Swift")) }
                .withMessage("Swift cannot touch down: it is in orbit")
        }
    }

    @Nested
    inner class WhenLanding {

        private val underTest = Landing

        @Test
        fun `touching down docks the ship`() {
            assertThat(underTest.touchDown(anyShip())).isEqualTo(Docked)
        }

        @Test
        fun `cannot launch`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.launch(aShip(name = "Swift")) }
                .withMessage("Swift cannot launch: it is landing")
        }

        @Test
        fun `cannot reach orbit`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.reachOrbit(aShip(name = "Swift")) }
                .withMessage("Swift cannot reach orbit: it is landing")
        }

        @Test
        fun `cannot begin landing`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.beginLanding(aShip(name = "Swift")) }
                .withMessage("Swift cannot begin landing: it is landing")
        }
    }
}
