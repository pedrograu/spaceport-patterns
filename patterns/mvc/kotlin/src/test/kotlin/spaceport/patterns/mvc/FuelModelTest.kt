package spaceport.patterns.mvc

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class FuelModelTest {

    private val underTest = aModel(
        aShip(name = "Swift", fuelPercent = 40, priority = 1),
        aShip(name = "Ore Mule", fuelPercent = 35, priority = 2),
    )

    @Nested
    inner class OnSuccess {

        @Test
        fun `lists the ships in the order they were given`() {
            assertThat(underTest.ships).extracting<String> { it.name }.containsExactly("Swift", "Ore Mule")
        }

        @Test
        fun `fills the tank when refuelling`() {
            underTest.refuel("Ore Mule")

            assertThat(underTest.ship("Ore Mule").fuelPercent).isEqualTo(100)
        }

        @Test
        fun `moves the ship one step up when raising its priority`() {
            underTest.raisePriority("Ore Mule")

            assertThat(underTest.ship("Ore Mule").priority).isEqualTo(1)
        }
    }

    @Nested
    inner class WhenSubscribed {

        private val calls = mutableListOf<String>()

        @Test
        fun `notifies the listener after a refuel`() {
            underTest.subscribe { calls += "changed" }

            underTest.refuel("Swift")

            assertThat(calls).containsExactly("changed")
        }

        @Test
        fun `notifies the listener after a priority change`() {
            underTest.subscribe { calls += "changed" }

            underTest.raisePriority("Ore Mule")

            assertThat(calls).containsExactly("changed")
        }

        @Test
        fun `lets the listener read the new state`() {
            val seen = mutableListOf<Int>()
            underTest.subscribe { seen += underTest.ship("Swift").fuelPercent }

            underTest.refuel("Swift")

            assertThat(seen).containsExactly(100)
        }

        @Test
        fun `stays silent when a change is rejected`() {
            underTest.subscribe { calls += "changed" }

            assertThatIllegalArgumentException().isThrownBy { underTest.raisePriority("Swift") }

            assertThat(calls).isEmpty()
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects an unknown ship`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.refuel("Lookout") }
                .withMessage("Unknown ship: Lookout")
        }

        @Test
        fun `rejects raising a ship already at the top`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.raisePriority("Swift") }
                .withMessage("Swift already has priority 1")
        }

        @Test
        fun `rejects the same ship tracked twice`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aModel(aShip(name = "Swift"), aShip(name = "Swift")) }
                .withMessage("Ship tracked twice: Swift")
        }
    }

    @Nested
    inner class ShipStatusValidation {

        @Test
        fun `rejects fuel below empty`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aShip(fuelPercent = -1) }
                .withMessage("Fuel must be between 0 and 100%: -1%")
        }

        @Test
        fun `rejects fuel above full`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aShip(fuelPercent = 101) }
                .withMessage("Fuel must be between 0 and 100%: 101%")
        }

        @Test
        fun `rejects a priority below one`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aShip(priority = 0) }
                .withMessage("Priority must be at least 1: 0")
        }
    }
}
