package spaceport.patterns.facade

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class SubsystemsTest {

    private val screen = mutableListOf<String>()

    @Nested
    inner class FuelSystemOnItsOwn {

        private val underTest = FuelSystem { screen += it }

        @Test
        fun `fills the tanks`() {
            underTest.fill("Swift")

            assertThat(screen).containsExactly("Fuel system     | Swift: tanks filled")
        }

        @Test
        fun `drains the tanks`() {
            underTest.drain("Swift")

            assertThat(screen).containsExactly("Fuel system     | Swift: tanks drained")
        }
    }

    @Nested
    inner class CommsOnItsOwn {

        private val underTest = Comms { screen += it }

        @Test
        fun `checks the link to launch control`() {
            underTest.checkLink("Swift")

            assertThat(screen).containsExactly("Comms           | Swift: link to launch control checked")
        }
    }

    @Nested
    inner class FlightComputerOnItsOwn {

        private val underTest = FlightComputer { screen += it }

        @Test
        fun `loads the course`() {
            underTest.loadCourse("Swift")

            assertThat(screen).containsExactly("Flight computer | Swift: course loaded")
        }

        @Test
        fun `ignites the engines`() {
            underTest.ignite("Swift")

            assertThat(screen).containsExactly("Flight computer | Swift: engines ignited")
        }

        @Test
        fun `shuts down the engines`() {
            underTest.shutDown("Swift")

            assertThat(screen).containsExactly("Flight computer | Swift: engines shut down")
        }
    }

    @Nested
    inner class DockingClampsOnTheirOwn {

        private val underTest = DockingClamps { screen += it }

        @Test
        fun `releases the ship`() {
            underTest.release("Swift")

            assertThat(screen).containsExactly("Docking clamps  | Swift: released")
        }

        @Test
        fun `locks the ship`() {
            underTest.lock("Swift")

            assertThat(screen).containsExactly("Docking clamps  | Swift: locked")
        }
    }
}
