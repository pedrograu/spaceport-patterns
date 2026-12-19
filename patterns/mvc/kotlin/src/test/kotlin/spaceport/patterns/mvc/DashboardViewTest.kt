package spaceport.patterns.mvc

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class DashboardViewTest {

    private val model = aModel(
        aShip(name = "Swift", fuelPercent = 40, priority = 1),
        aShip(name = "Ore Mule", fuelPercent = 35, priority = 2),
    )
    private val screen = mutableListOf<String>()
    private val pressed = mutableListOf<String>()
    private val recording = object : DashboardController {
        override fun refuel(ship: String) {
            pressed += "refuel $ship"
        }

        override fun raisePriority(ship: String) {
            pressed += "raise $ship"
        }
    }

    @Nested
    inner class AsAComposite {

        @Test
        fun `renders every panel in order`() {
            val underTest = DashboardView(
                model, recording, { screen += it },
                SummaryPanel(), ShipPanel("Swift"), ShipPanel("Ore Mule"),
            )

            assertThat(underTest.render(model.ships)).containsExactly(
                "Fuel dashboard | low on fuel: 2 of 2",
                "Swift    |  40% fuel | priority 1",
                "Ore Mule |  35% fuel | priority 2",
            )
        }

        @Test
        fun `renders a dashboard nested inside another`() {
            val inner = DashboardView(model, recording, { screen += it }, ShipPanel("Ore Mule"))
            val underTest = DashboardView(model, recording, { screen += it }, SummaryPanel(), inner)

            assertThat(underTest.render(model.ships)).containsExactly(
                "Fuel dashboard | low on fuel: 2 of 2",
                "Ore Mule |  35% fuel | priority 2",
            )
        }

        @Test
        fun `renders nothing without panels`() {
            val underTest = DashboardView(model, recording, { screen += it })

            assertThat(underTest.render(model.ships)).isEmpty()
        }
    }

    @Nested
    inner class AsAnObserver {

        private val underTest = DashboardView(model, recording, { screen += it }, ShipPanel("Swift"))

        @Test
        fun `draws the model on the screen`() {
            underTest.draw()

            assertThat(screen).containsExactly("Swift    |  40% fuel | priority 1")
        }

        @Test
        fun `redraws when the model changes`() {
            model.subscribe(underTest)

            model.refuel("Swift")

            assertThat(screen).containsExactly("Swift    | 100% fuel | priority 1")
        }
    }

    @Nested
    inner class WhenTheOperatorPressesAButton {

        private val underTest = DashboardView(model, recording, { screen += it })

        @Test
        fun `passes a refuel to the controller`() {
            underTest.refuelPressed("Swift")

            assertThat(pressed).containsExactly("refuel Swift")
        }

        @Test
        fun `passes a priority raise to the controller`() {
            underTest.raisePriorityPressed("Ore Mule")

            assertThat(pressed).containsExactly("raise Ore Mule")
        }

        @Test
        fun `uses the new controller after a switch`() {
            val log = mutableListOf<String>()
            underTest.controller = TrainingController(model) { log += it }

            underTest.refuelPressed("Swift")

            assertThat(pressed).isEmpty()
            assertThat(log).hasSize(1)
        }
    }
}
