package spaceport.patterns.factorymethod

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipyardTest {

    @Nested
    inner class OnDelivery {

        @Test
        fun `assembles, tests and fuels the ship it builds`() {
            val steps = mutableListOf<String>()
            val underTest = aShipyard(
                name = "Tycho shipyard",
                ship = aShip(name = "Test hull", feature = "checked for leaks"),
                log = { steps += it },
            )

            underTest.deliver()

            assertThat(steps).containsExactly(
                "Tycho shipyard: assembling Test hull",
                "Tycho shipyard: testing Test hull, checked for leaks",
                "Tycho shipyard: Test hull fuelled and delivered",
            )
        }

        @Test
        fun `returns the ship it builds`() {
            val built = anyShip()
            val underTest = aShipyard(ship = built)

            assertThat(underTest.deliver()).isSameAs(built)
        }
    }
}
