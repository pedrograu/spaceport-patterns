package spaceport.patterns.iterator

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PriorityCargoBayTest {

    private val underTest = PriorityCargoBay()

    @Nested
    inner class WhenEmpty {

        @Test
        fun `yields no shipments`() {
            assertThat(underTest).isEmpty()
        }
    }

    @Nested
    inner class WhenLoaded {

        @Test
        fun `yields the most urgent shipments first`() {
            underTest.load(3, aShipment(name = "Spare parts"))
            underTest.load(1, aShipment(name = "Medical supplies"))
            underTest.load(2, aShipment(name = "Survey drones"))

            assertThat(underTest.map { it.name }).containsExactly("Medical supplies", "Survey drones", "Spare parts")
        }

        @Test
        fun `keeps the loading order within a priority`() {
            underTest.load(1, aShipment(name = "Medical supplies"))
            underTest.load(1, aShipment(name = "Lab samples"))

            assertThat(underTest.map { it.name }).containsExactly("Medical supplies", "Lab samples")
        }
    }
}
