package spaceport.patterns.mvc

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ControllersTest {

    private val oreMule = aShip(name = "Ore Mule", fuelPercent = 35, priority = 2)
    private val model = aModel(oreMule)

    @Nested
    inner class Live {

        private val underTest = LiveController(model)

        @Test
        fun `refuels the ship in the model`() {
            underTest.refuel("Ore Mule")

            assertThat(model.ship("Ore Mule").fuelPercent).isEqualTo(100)
        }

        @Test
        fun `raises the priority in the model`() {
            underTest.raisePriority("Ore Mule")

            assertThat(model.ship("Ore Mule").priority).isEqualTo(1)
        }
    }

    @Nested
    inner class Training {

        private val log = mutableListOf<String>()
        private val underTest = TrainingController(model) { log += it }

        @Test
        fun `logs the refuel it would do`() {
            underTest.refuel("Ore Mule")

            assertThat(log).containsExactly("training: would refuel Ore Mule from 35%")
        }

        @Test
        fun `leaves the model unchanged when refuelling`() {
            underTest.refuel("Ore Mule")

            assertThat(model.ship("Ore Mule")).isEqualTo(oreMule)
        }

        @Test
        fun `logs the priority raise it would do`() {
            underTest.raisePriority("Ore Mule")

            assertThat(log).containsExactly("training: would raise the priority of Ore Mule from 2")
        }

        @Test
        fun `leaves the model unchanged when raising the priority`() {
            underTest.raisePriority("Ore Mule")

            assertThat(model.ship("Ore Mule")).isEqualTo(oreMule)
        }
    }
}
