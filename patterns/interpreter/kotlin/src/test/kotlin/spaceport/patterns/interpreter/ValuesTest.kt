package spaceport.patterns.interpreter

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ValuesTest {

    @Nested
    inner class FuelValue {

        private val underTest = Fuel

        @Test
        fun `reads the fuel percent`() {
            assertThat(underTest.interpret(aReading(fuelPercent = 37))).isEqualTo(37)
        }
    }

    @Nested
    inner class HullValue {

        private val underTest = Hull

        @Test
        fun `reads the hull temperature`() {
            assertThat(underTest.interpret(aReading(hullKelvin = 1180))).isEqualTo(1180)
        }
    }

    @Nested
    inner class ConstantValue {

        private val underTest = Constant(20)

        @Test
        fun `returns its number whatever the reading`() {
            assertThat(underTest.interpret(anyReading())).isEqualTo(20)
        }
    }
}
