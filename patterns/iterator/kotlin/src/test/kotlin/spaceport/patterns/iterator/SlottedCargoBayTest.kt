package spaceport.patterns.iterator

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class SlottedCargoBayTest {

    private val underTest = SlottedCargoBay(4)

    @Nested
    inner class WhenAllSlotsAreEmpty {

        @Test
        fun `yields no shipments`() {
            assertThat(underTest).isEmpty()
        }
    }

    @Nested
    inner class WhenSomeSlotsAreFilled {

        @Test
        fun `skips the empty slots`() {
            underTest.load(1, aShipment(name = "Water ice"))
            underTest.load(3, aShipment(name = "Mining drills"))

            assertThat(underTest.map { it.name }).containsExactly("Water ice", "Mining drills")
        }

        @Test
        fun `yields shipments in slot order not loading order`() {
            underTest.load(3, aShipment(name = "Mining drills"))
            underTest.load(0, aShipment(name = "Water ice"))

            assertThat(underTest.map { it.name }).containsExactly("Water ice", "Mining drills")
        }

        @Test
        fun `yields the last shipment loaded into a slot`() {
            underTest.load(2, aShipment(name = "Water ice"))
            underTest.load(2, aShipment(name = "Mining drills"))

            assertThat(underTest.map { it.name }).containsExactly("Mining drills")
        }
    }

    @Nested
    inner class WhenLoadingIntoASlotItDoesNotHave {

        @Test
        fun `rejects a negative slot`() {
            assertThatThrownBy { underTest.load(-1, anyShipment()) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessage("No slot -1 in a bay of 4 slots")
        }

        @Test
        fun `rejects a slot past the end`() {
            assertThatThrownBy { underTest.load(4, anyShipment()) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessage("No slot 4 in a bay of 4 slots")
        }
    }

    @Nested
    inner class ItsIterator {

        @Test
        fun `does not move on when asked twice for a next shipment`() {
            val shipment = anyShipment()
            underTest.load(2, shipment)
            val iterator = underTest.iterator()

            iterator.hasNext()
            iterator.hasNext()

            assertThat(iterator.next()).isEqualTo(shipment)
        }

        @Test
        fun `gives the next shipment without asking first`() {
            val shipment = anyShipment()
            underTest.load(3, shipment)

            assertThat(underTest.iterator().next()).isEqualTo(shipment)
        }
    }
}
