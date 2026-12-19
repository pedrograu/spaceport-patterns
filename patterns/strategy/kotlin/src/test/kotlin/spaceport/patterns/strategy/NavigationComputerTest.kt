package spaceport.patterns.strategy

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import spaceport.patterns.strategy.Place.EUROPA
import spaceport.patterns.strategy.Place.LUNA
import spaceport.patterns.strategy.Place.MARS

class NavigationComputerTest {

    @Nested
    inner class OnSuccess {

        @Test
        fun `offers the strategy only the routes between the places`() {
            val offered = mutableListOf<Route>()
            val underTest = NavigationComputer(
                aStarChart(
                    aRoute(name = "Direct burn", from = LUNA, to = MARS),
                    aRoute(name = "Ice run", from = LUNA, to = EUROPA),
                    aRoute(name = "Hohmann transfer", from = LUNA, to = MARS),
                ),
                RouteStrategy { candidates -> candidates.also { offered += it }.first() },
            )

            underTest.plot(LUNA, MARS)

            assertThat(offered).extracting<String> { it.name }.containsExactly("Direct burn", "Hohmann transfer")
        }

        @Test
        fun `returns the route the strategy chooses`() {
            val underTest = NavigationComputer(
                aStarChart(aRoute(name = "Direct burn"), aRoute(name = "Hohmann transfer")),
                RouteStrategy { candidates -> candidates.last() },
            )

            val plotted = underTest.plot(LUNA, MARS)

            assertThat(plotted.name).isEqualTo("Hohmann transfer")
        }

        @Test
        fun `uses the new strategy after a switch`() {
            val underTest = NavigationComputer(
                aStarChart(
                    aRoute(name = "Direct burn", travelDays = 70, risk = Risk.MEDIUM),
                    aRoute(name = "Hohmann transfer", travelDays = 260, risk = Risk.LOW),
                ),
                fastest,
            )

            underTest.strategy = safest
            val plotted = underTest.plot(LUNA, MARS)

            assertThat(plotted.name).isEqualTo("Hohmann transfer")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a journey with no known route`() {
            val underTest = NavigationComputer(aStarChart(anyRoute()), fastest)

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.plot(MARS, EUROPA) }
                .withMessage("No route from MARS to EUROPA")
        }
    }
}
