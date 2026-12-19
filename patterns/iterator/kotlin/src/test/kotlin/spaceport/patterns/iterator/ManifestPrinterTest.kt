package spaceport.patterns.iterator

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ManifestPrinterTest {

    private val screen = mutableListOf<String>()
    private val underTest = ManifestPrinter { screen += it }

    @Nested
    inner class WithCargo {

        @Test
        fun `prints the header and one line per shipment`() {
            underTest.print(
                "Hauler",
                listOf(
                    aShipment(name = "Water ice", weightTonnes = 55, destination = Place.EARTH),
                    aShipment(name = "Mining drills", weightTonnes = 30, destination = Place.MARS),
                ),
            )

            assertThat(screen).containsExactly(
                "Hauler manifest:",
                "  Water ice         55 t -> EARTH",
                "  Mining drills     30 t -> MARS",
            )
        }
    }

    @Nested
    inner class WithoutCargo {

        @Test
        fun `says the bay is empty`() {
            underTest.print("Courier Swift", emptyList())

            assertThat(screen).containsExactly("Courier Swift manifest:", "  (empty)")
        }
    }
}
