package spaceport.patterns.decorator

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class BasicShipmentTest {

    @Nested
    inner class OnSuccess {

        private val underTest = BasicShipment(12)

        @Test
        fun `charges one hundred credits per tonne`() {
            assertThat(underTest.price()).isEqualTo(1200)
        }

        @Test
        fun `describes itself with its weight`() {
            assertThat(underTest.description()).isEqualTo("Basic shipment (12 t)")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a weight that is not positive`() {
            assertThatIllegalArgumentException()
                .isThrownBy { BasicShipment(0) }
                .withMessage("Weight must be positive: 0 t")
        }
    }
}
