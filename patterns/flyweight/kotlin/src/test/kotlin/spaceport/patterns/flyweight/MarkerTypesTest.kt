package spaceport.patterns.flyweight

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class MarkerTypesTest {

    private val underTest = MarkerTypes()

    @Nested
    inner class OnSuccess {

        @Test
        fun `returns the same instance for the same key`() {
            val first = underTest["hazard"]
            val second = underTest["hazard"]

            assertThat(second).isSameAs(first)
        }

        @Test
        fun `returns distinct instances for different keys`() {
            val hazard = underTest["hazard"]
            val waypoint = underTest["waypoint"]

            assertThat(waypoint).isNotSameAs(hazard)
        }

        @Test
        fun `creates each type only once`() {
            underTest["hazard"]
            underTest["hazard"]
            underTest["refuelling"]

            assertThat(underTest.count).isEqualTo(2)
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects an unknown key`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest["comet"] }
                .withMessage("Unknown marker type: comet")
        }

        @Test
        fun `does not count a rejected key`() {
            assertThatIllegalArgumentException().isThrownBy { underTest["comet"] }

            assertThat(underTest.count).isZero()
        }
    }
}
