package spaceport.patterns.command

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class CommandsTest {

    @Nested
    inner class DeploySolarPanelsCommand {

        private val panels = SolarPanels()
        private val underTest = DeploySolarPanels(panels)

        @Test
        fun `deploys the panels`() {
            underTest.execute()

            assertThat(panels.isDeployed).isTrue()
        }

        @Test
        fun `retracts panels it deployed when undone`() {
            underTest.execute()

            underTest.undo()

            assertThat(panels.isDeployed).isFalse()
        }

        @Test
        fun `leaves deployed panels that were already deployed when undone`() {
            panels.deploy()
            underTest.execute()

            underTest.undo()

            assertThat(panels.isDeployed).isTrue()
        }

        @Test
        fun `describes itself`() {
            assertThat(underTest.description).isEqualTo("Deploy solar panels")
        }
    }

    @Nested
    inner class OpenCargoBayCommand {

        private val bay = CargoBay()
        private val underTest = OpenCargoBay(bay)

        @Test
        fun `opens the bay`() {
            underTest.execute()

            assertThat(bay.isOpen).isTrue()
        }

        @Test
        fun `closes a bay it opened when undone`() {
            underTest.execute()

            underTest.undo()

            assertThat(bay.isOpen).isFalse()
        }

        @Test
        fun `leaves open a bay that was already open when undone`() {
            bay.open()
            underTest.execute()

            underTest.undo()

            assertThat(bay.isOpen).isTrue()
        }

        @Test
        fun `describes itself`() {
            assertThat(underTest.description).isEqualTo("Open cargo bay")
        }
    }

    @Nested
    inner class FireThrustersCommand {

        private val thrusters = Thrusters()
        private val underTest = FireThrusters(thrusters, seconds = 10)

        @Test
        fun `gains one metre per second for each second of burn`() {
            underTest.execute()

            assertThat(thrusters.speed).isEqualTo(10)
        }

        @Test
        fun `undoes the burn with a reverse burn of the same length`() {
            thrusters.fire(5)
            underTest.execute()

            underTest.undo()

            assertThat(thrusters.speed).isEqualTo(5)
        }

        @Test
        fun `describes the length of the burn`() {
            assertThat(underTest.description).isEqualTo("Fire thrusters for 10 s")
        }

        @Test
        fun `rejects a burn shorter than one second`() {
            assertThatIllegalArgumentException()
                .isThrownBy { FireThrusters(thrusters, seconds = 0) }
                .withMessage("A burn must last at least 1 s")
        }
    }

    @Nested
    inner class MacroCommandOfTwo {

        private val calls = mutableListOf<String>()
        private val underTest = MacroCommand(
            "Prepare for docking",
            aCommand("open bay", calls),
            aCommand("fire thrusters", calls),
        )

        @Test
        fun `executes every command in order`() {
            underTest.execute()

            assertThat(calls).containsExactly("execute open bay", "execute fire thrusters")
        }

        @Test
        fun `undoes every command in reverse order`() {
            underTest.undo()

            assertThat(calls).containsExactly("undo fire thrusters", "undo open bay")
        }

        @Test
        fun `uses its own description`() {
            assertThat(underTest.description).isEqualTo("Prepare for docking")
        }
    }
}
