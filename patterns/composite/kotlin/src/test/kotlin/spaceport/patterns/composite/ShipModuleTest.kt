package spaceport.patterns.composite

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipModuleTest {

    @Nested
    inner class OnSuccess {

        @Test
        fun `weighs its own mass`() {
            val underTest = aModule(name = "Engine", massTonnes = 300)

            assertThat(underTest.massTonnes).isEqualTo(300)
        }

        @Test
        fun `describes itself on one line`() {
            val underTest = aModule(name = "Engine", massTonnes = 300)

            assertThat(underTest.describe()).containsExactly("Engine: 300 t")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a mass that is not positive`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aModule(name = "Engine", massTonnes = 0) }
                .withMessage("Mass must be positive: 0 t")
        }
    }
}
