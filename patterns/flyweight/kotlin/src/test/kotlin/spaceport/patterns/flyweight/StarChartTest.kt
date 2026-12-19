package spaceport.patterns.flyweight

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class StarChartTest {

    private val underTest = aStarChart()

    @Nested
    inner class OnSuccess {

        @Test
        fun `counts every placed marker`() {
            underTest.place("hazard", 0, 0)
            underTest.place("waypoint", 5, 5)
            underTest.place("hazard", 9, 9)

            assertThat(underTest.markerCount).isEqualTo(3)
        }

        @Test
        fun `gives markers of the same type one shared type object`() {
            val first = underTest.place("waypoint", 0, 0)
            val second = underTest.place("waypoint", 50, 80)

            assertThat(second.type).isSameAs(first.type)
        }

        @Test
        fun `keeps one type object per type however many markers`() {
            repeat(1000) { i -> underTest.place(if (i % 2 == 0) "hazard" else "refuelling", i, i) }

            assertThat(underTest.typeCount).isEqualTo(2)
        }

        @Test
        fun `renders each marker at its own position`() {
            underTest.place("refuelling", 3, 4)
            val marker = underTest.place("refuelling", 120, 75)

            assertThat(marker.render()).isEqualTo("[F] Refuelling station (green) at (120, 75)")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a marker of an unknown type`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.place("comet", 0, 0) }
                .withMessage("Unknown marker type: comet")
        }

        @Test
        fun `places nothing when the type is unknown`() {
            assertThatIllegalArgumentException().isThrownBy { underTest.place("comet", 0, 0) }

            assertThat(underTest.markerCount).isZero()
        }
    }
}
