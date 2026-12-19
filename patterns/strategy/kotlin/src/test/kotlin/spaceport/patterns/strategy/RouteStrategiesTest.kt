package spaceport.patterns.strategy

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class RouteStrategiesTest {

    @Nested
    inner class Fastest {

        private val underTest = fastest

        @Test
        fun `chooses the route with the fewest travel days`() {
            val chosen = underTest.choose(
                listOf(
                    aRoute(name = "Hohmann transfer", travelDays = 260),
                    aRoute(name = "Direct burn", travelDays = 70),
                    aRoute(name = "Venus flyby", travelDays = 180),
                )
            )

            assertThat(chosen.name).isEqualTo("Direct burn")
        }
    }

    @Nested
    inner class FuelEfficient {

        private val underTest = fuelEfficient

        @Test
        fun `chooses the route that burns the least fuel`() {
            val chosen = underTest.choose(
                listOf(
                    aRoute(name = "Direct burn", fuelTonnes = 900),
                    aRoute(name = "Venus flyby", fuelTonnes = 250),
                    aRoute(name = "Hohmann transfer", fuelTonnes = 400),
                )
            )

            assertThat(chosen.name).isEqualTo("Venus flyby")
        }
    }

    @Nested
    inner class Safest {

        private val underTest = safest

        @Test
        fun `chooses the route with the lowest risk`() {
            val chosen = underTest.choose(
                listOf(
                    aRoute(name = "Venus flyby", risk = Risk.HIGH),
                    aRoute(name = "Hohmann transfer", risk = Risk.LOW),
                    aRoute(name = "Direct burn", risk = Risk.MEDIUM),
                )
            )

            assertThat(chosen.name).isEqualTo("Hohmann transfer")
        }

        @Test
        fun `chooses the quicker route when risks tie`() {
            val chosen = underTest.choose(
                listOf(
                    aRoute(name = "Long way round", risk = Risk.LOW, travelDays = 300),
                    aRoute(name = "Hohmann transfer", risk = Risk.LOW, travelDays = 260),
                )
            )

            assertThat(chosen.name).isEqualTo("Hohmann transfer")
        }
    }
}
