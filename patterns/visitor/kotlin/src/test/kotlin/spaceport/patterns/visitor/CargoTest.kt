package spaceport.patterns.visitor

import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class CargoTest {

    @Nested
    inner class OnError {

        @Test
        fun `rejects bulk cargo with a weight that is not positive`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aBulkCargo(weightTonnes = 0) }
                .withMessage("Weight must be positive: 0 t")
        }

        @Test
        fun `rejects hazardous cargo with a weight that is not positive`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aHazardousCargo(weightTonnes = -5) }
                .withMessage("Weight must be positive: -5 t")
        }

        @Test
        fun `rejects perishable cargo with a weight that is not positive`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aPerishableCargo(weightTonnes = 0) }
                .withMessage("Weight must be positive: 0 t")
        }

        @Test
        fun `rejects a hazard class below 1`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aHazardousCargo(hazardClass = 0) }
                .withMessage("Hazard class must be between 1 and 9: 0")
        }

        @Test
        fun `rejects a hazard class above 9`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aHazardousCargo(hazardClass = 10) }
                .withMessage("Hazard class must be between 1 and 9: 10")
        }
    }
}
