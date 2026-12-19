package spaceport.patterns.facade

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class LaunchSequenceTest {

    private val screen = mutableListOf<String>()
    private val underTest = aLaunchSequence { screen += it }

    @Nested
    inner class WhenLaunching {

        @Test
        fun `runs the launch steps in order`() {
            underTest.launch("Swift")

            assertThat(screen).containsExactly(
                "Fuel system     | Swift: tanks filled",
                "Comms           | Swift: link to launch control checked",
                "Flight computer | Swift: course loaded",
                "Docking clamps  | Swift: released",
                "Flight computer | Swift: engines ignited",
            )
        }

        @Test
        fun `applies every step to the given ship`() {
            underTest.launch(anyShip())

            assertThat(screen).hasSize(5).allMatch { "| any-ship: " in it }
        }
    }

    @Nested
    inner class WhenAborting {

        @Test
        fun `runs the abort steps in order`() {
            underTest.abort("Swift")

            assertThat(screen).containsExactly(
                "Flight computer | Swift: engines shut down",
                "Docking clamps  | Swift: locked",
                "Fuel system     | Swift: tanks drained",
            )
        }

        @Test
        fun `applies every step to the given ship`() {
            underTest.abort(anyShip())

            assertThat(screen).hasSize(3).allMatch { "| any-ship: " in it }
        }
    }
}
