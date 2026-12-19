package spaceport.patterns.visitor

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class CustomsInspectionTest {

    private val underTest = ::customsInspection

    @Nested
    inner class ForBulkCargo {

        @Test
        fun `clears it`() {
            assertThat(underTest(anyBulkCargo())).isEqualTo("cleared")
        }
    }

    @Nested
    inner class ForHazardousCargo {

        @Test
        fun `clears it with a permit on board`() {
            assertThat(underTest(aHazardousCargo(permitOnBoard = true))).isEqualTo("cleared")
        }

        @Test
        fun `holds it without a permit`() {
            assertThat(underTest(aHazardousCargo(permitOnBoard = false))).isEqualTo("held (no hazard permit)")
        }
    }

    @Nested
    inner class ForPerishableCargo {

        @Test
        fun `clears it with a temperature log`() {
            assertThat(underTest(aPerishableCargo(temperatureLogged = true))).isEqualTo("cleared")
        }

        @Test
        fun `holds it without a temperature log`() {
            assertThat(underTest(aPerishableCargo(temperatureLogged = false))).isEqualTo("held (no temperature log)")
        }
    }
}
