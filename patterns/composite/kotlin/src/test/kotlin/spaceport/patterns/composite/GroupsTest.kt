package spaceport.patterns.composite

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class GroupsTest {

    @Nested
    inner class ShipWithModules {

        private val underTest = Ship("Swift", aModule("Engine", 60), aModule("Comms", 10))

        @Test
        fun `weighs as much as its modules`() {
            assertThat(underTest.massTonnes).isEqualTo(70)
        }

        @Test
        fun `lists its modules indented under its name`() {
            assertThat(underTest.describe()).containsExactly(
                "Swift: 70 t",
                "  Engine: 60 t",
                "  Comms: 10 t",
            )
        }
    }

    @Nested
    inner class SquadronWithShips {

        private val underTest = Squadron(
            "Lunar Freight",
            Ship("Dust Runner", aModule("Cargo bay", 850)),
            Ship("Swift", aModule("Engine", 60)),
        )

        @Test
        fun `weighs as much as its ships`() {
            assertThat(underTest.massTonnes).isEqualTo(910)
        }

        @Test
        fun `lists each ship with its modules`() {
            assertThat(underTest.describe()).containsExactly(
                "Lunar Freight: 910 t",
                "  Dust Runner: 850 t",
                "    Cargo bay: 850 t",
                "  Swift: 60 t",
                "    Engine: 60 t",
            )
        }
    }

    @Nested
    inner class WhenNested {

        private val underTest = Squadron(
            "Orbital Freight",
            Squadron("Lunar Freight", Ship("Swift", aModule("Engine", 60))),
            Ship("Dust Runner", aModule("Cargo bay", 850)),
        )

        @Test
        fun `includes the mass of the squadrons inside`() {
            assertThat(underTest.massTonnes).isEqualTo(910)
        }

        @Test
        fun `indents each level one step further`() {
            assertThat(underTest.describe()).containsExactly(
                "Orbital Freight: 910 t",
                "  Lunar Freight: 60 t",
                "    Swift: 60 t",
                "      Engine: 60 t",
                "  Dust Runner: 850 t",
                "    Cargo bay: 850 t",
            )
        }
    }

    @Nested
    inner class WhenEmpty {

        private val underTest = Squadron("Lunar Freight")

        @Test
        fun `weighs nothing`() {
            assertThat(underTest.massTonnes).isZero()
        }

        @Test
        fun `describes only itself`() {
            assertThat(underTest.describe()).containsExactly("Lunar Freight: 0 t")
        }
    }
}
