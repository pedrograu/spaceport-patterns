package spaceport.patterns.prototype

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipCatalogueTest {

    private val underTest = ShipCatalogue()

    @Nested
    inner class OnSuccess {

        @Test
        fun `creates a copy of the registered template`() {
            val template = aShip(name = "Standard courier")
            underTest.register("standard courier", template)

            val ship = underTest.create("standard courier")

            assertThat(ship).isNotSameAs(template).usingRecursiveComparison().isEqualTo(template)
        }

        @Test
        fun `creates a new ship on every call`() {
            underTest.register("standard courier", anyShip())

            val first = underTest.create("standard courier")
            val second = underTest.create("standard courier")

            assertThat(first).isNotSameAs(second)
        }

        @Test
        fun `creates from the template registered under the key`() {
            underTest.register("standard courier", aShip(name = "Standard courier"))
            underTest.register("ore hauler", aShip(name = "Ore hauler"))

            val ship = underTest.create("ore hauler")

            assertThat(ship.name).isEqualTo("Ore hauler")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects an unknown key`() {
            underTest.register("standard courier", anyShip())

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.create("heavy tug") }
                .withMessage("No template named heavy tug")
        }

        @Test
        fun `rejects a key that is already registered`() {
            underTest.register("standard courier", anyShip())

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.register("standard courier", anyShip()) }
                .withMessage("A template named standard courier is already registered")
        }
    }
}
