package spaceport.patterns.decorator

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class AddOnsTest {

    @Nested
    inner class WithCryoStorage {

        private val underTest = CryoStorage(aCargo(description = "Ice cores", price = 1000))

        @Test
        fun `adds a fixed fee of three hundred credits`() {
            assertThat(underTest.price()).isEqualTo(1300)
        }

        @Test
        fun `appends cryo-storage to the description`() {
            assertThat(underTest.description()).isEqualTo("Ice cores, cryo-storage")
        }
    }

    @Nested
    inner class WithInsurance {

        private val underTest = Insurance(aCargo(description = "Ice cores", price = 1000))

        @Test
        fun `adds ten percent of the wrapped price`() {
            assertThat(underTest.price()).isEqualTo(1100)
        }

        @Test
        fun `appends insurance to the description`() {
            assertThat(underTest.description()).isEqualTo("Ice cores, insurance")
        }

        @Test
        fun `drops fractions of a credit`() {
            val underTest = Insurance(aCargo(price = 1005))

            assertThat(underTest.price()).isEqualTo(1105)
        }
    }

    @Nested
    inner class WithPriorityHandling {

        private val underTest = PriorityHandling(aCargo(description = "Ice cores", price = 1000))

        @Test
        fun `adds half of the wrapped price`() {
            assertThat(underTest.price()).isEqualTo(1500)
        }

        @Test
        fun `appends priority to the description`() {
            assertThat(underTest.description()).isEqualTo("Ice cores, priority")
        }
    }

    @Nested
    inner class WhenStacked {

        @Test
        fun `prices each add-on on top of everything it wraps`() {
            val underTest = PriorityHandling(Insurance(CryoStorage(aBasicShipment(12))))

            assertThat(underTest.price()).isEqualTo(2475)
        }

        @Test
        fun `lists the add-ons in the order they were added`() {
            val underTest = PriorityHandling(Insurance(CryoStorage(aBasicShipment(12))))

            assertThat(underTest.description()).isEqualTo("Basic shipment (12 t), cryo-storage, insurance, priority")
        }

        @Test
        fun `insures only what it wraps`() {
            val underTest = CryoStorage(Insurance(aBasicShipment(12)))

            assertThat(underTest.price()).isEqualTo(1620)
        }
    }
}
