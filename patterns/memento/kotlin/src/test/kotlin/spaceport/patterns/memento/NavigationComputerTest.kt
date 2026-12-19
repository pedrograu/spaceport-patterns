package spaceport.patterns.memento

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class NavigationComputerTest {

    @Nested
    inner class WhenCorrectingCourse {

        @Test
        fun `turns to the new heading and burns the fuel`() {
            val underTest = aNavigationComputer(position = "Luna orbit", heading = 90, fuel = 120)

            underTest.correctCourse(newHeading = 135, burnTonnes = 50)

            assertThat(underTest.status).isEqualTo("Luna orbit, heading 135, fuel 70 t")
        }
    }

    @Nested
    inner class WhenRestoring {

        @Test
        fun `returns to the saved course`() {
            val underTest = aNavigationComputer(position = "Luna orbit", heading = 90, fuel = 120)
            val snapshot = underTest.save()
            underTest.correctCourse(newHeading = 135, burnTonnes = 50)

            underTest.restore(snapshot)

            assertThat(underTest.status).isEqualTo("Luna orbit, heading 090, fuel 120 t")
        }

        @Test
        fun `keeps the snapshot unchanged by later corrections`() {
            val underTest = aNavigationComputer(position = "Luna orbit", heading = 90, fuel = 120)
            val snapshot = underTest.save()
            underTest.correctCourse(newHeading = 135, burnTonnes = 50)
            underTest.restore(snapshot)
            underTest.correctCourse(newHeading = 200, burnTonnes = 30)

            underTest.restore(snapshot)

            assertThat(underTest.status).isEqualTo("Luna orbit, heading 090, fuel 120 t")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a heading outside the compass`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aNavigationComputer(heading = 360) }
                .withMessage("Heading must be between 0 and 359, was 360")
        }

        @Test
        fun `rejects negative fuel`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aNavigationComputer(fuel = -5) }
                .withMessage("Fuel cannot be negative, was -5 t")
        }

        @Test
        fun `rejects a burn that uses no fuel`() {
            val underTest = anyNavigationComputer()

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.correctCourse(newHeading = 135, burnTonnes = 0) }
                .withMessage("A burn must use at least 1 t of fuel, was 0 t")
        }

        @Test
        fun `rejects a burn larger than the fuel left`() {
            val underTest = aNavigationComputer(fuel = 70)

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.correctCourse(newHeading = 135, burnTonnes = 90) }
                .withMessage("Not enough fuel for a 90 t burn: 70 t left")
        }

        @Test
        fun `keeps the course when a correction is rejected`() {
            val underTest = aNavigationComputer(position = "Luna orbit", heading = 90, fuel = 70)

            assertThatIllegalArgumentException().isThrownBy { underTest.correctCourse(newHeading = 135, burnTonnes = 90) }

            assertThat(underTest.status).isEqualTo("Luna orbit, heading 090, fuel 70 t")
        }
    }
}
