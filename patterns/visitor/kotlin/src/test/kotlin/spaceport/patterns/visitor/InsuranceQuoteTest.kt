package spaceport.patterns.visitor

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class InsuranceQuoteTest {

    @Nested
    inner class ForEachShipment {

        private val underTest = ::insuranceQuote

        @Test
        fun `charges 2 credits per tonne of bulk cargo`() {
            assertThat(underTest(aBulkCargo(weightTonnes = 400))).isEqualTo(800)
        }

        @Test
        fun `charges 10 credits per tonne per hazard class of hazardous cargo`() {
            assertThat(underTest(aHazardousCargo(weightTonnes = 50, hazardClass = 3))).isEqualTo(1500)
        }

        @Test
        fun `charges 5 credits per tonne plus spoilage cover for perishable cargo`() {
            assertThat(underTest(aPerishableCargo(weightTonnes = 20))).isEqualTo(600)
        }
    }

    @Nested
    inner class ForAManifest {

        private val underTest = ::totalInsurance

        @Test
        fun `adds up the quote for every shipment`() {
            val manifest = listOf(
                aBulkCargo(weightTonnes = 400),
                aHazardousCargo(weightTonnes = 50, hazardClass = 3),
                aPerishableCargo(weightTonnes = 20),
            )

            assertThat(underTest(manifest)).isEqualTo(2900)
        }

        @Test
        fun `quotes nothing for an empty manifest`() {
            assertThat(underTest(emptyList())).isZero()
        }
    }
}
