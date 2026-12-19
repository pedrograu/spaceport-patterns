package spaceport.patterns.mvc

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PanelsTest {

    @Nested
    inner class ShipPanelForAKnownShip {

        private val underTest = ShipPanel("Ore Mule")

        @Test
        fun `shows only its ship`() {
            val lines = underTest.render(
                listOf(
                    aShip(name = "Swift", fuelPercent = 100, priority = 1),
                    aShip(name = "Ore Mule", fuelPercent = 35, priority = 2),
                )
            )

            assertThat(lines).containsExactly("Ore Mule |  35% fuel | priority 2")
        }
    }

    @Nested
    inner class ShipPanelForAnUnknownShip {

        private val underTest = ShipPanel("Lookout")

        @Test
        fun `rejects the ship`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.render(listOf(aShip(name = "Swift"))) }
                .withMessage("Unknown ship: Lookout")
        }
    }

    @Nested
    inner class SummaryPanelLines {

        private val underTest = SummaryPanel()

        @Test
        fun `counts the ships below half a tank`() {
            val lines = underTest.render(
                listOf(aShip(fuelPercent = 40), aShip(fuelPercent = 35), aShip(fuelPercent = 80))
            )

            assertThat(lines).containsExactly("Fuel dashboard | low on fuel: 2 of 3")
        }

        @Test
        fun `does not count a ship at exactly half a tank`() {
            val lines = underTest.render(listOf(aShip(fuelPercent = 50)))

            assertThat(lines).containsExactly("Fuel dashboard | low on fuel: 0 of 1")
        }
    }
}
