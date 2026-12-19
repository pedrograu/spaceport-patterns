package spaceport.patterns.memento

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class FlightRecorderTest {

    private val log = mutableListOf<String>()
    private val computer = aNavigationComputer(position = "Luna orbit", heading = 90, fuel = 120)
    private val underTest = FlightRecorder(computer) { log += it }

    @Nested
    inner class WhenSaving {

        @Test
        fun `logs the save`() {
            underTest.save()

            assertThat(log).containsExactly("Recorder: course saved")
        }
    }

    @Nested
    inner class WhenRestoring {

        @Test
        fun `restores the saved course`() {
            underTest.save()
            computer.correctCourse(newHeading = 135, burnTonnes = 50)

            underTest.restoreLast()

            assertThat(computer.status).isEqualTo("Luna orbit, heading 090, fuel 120 t")
        }

        @Test
        fun `restores courses from newest to oldest`() {
            underTest.save()
            computer.correctCourse(newHeading = 135, burnTonnes = 50)
            underTest.save()
            computer.correctCourse(newHeading = 200, burnTonnes = 30)

            underTest.restoreLast()
            val afterFirstRestore = computer.status
            underTest.restoreLast()

            assertThat(listOf(afterFirstRestore, computer.status)).containsExactly(
                "Luna orbit, heading 135, fuel 70 t",
                "Luna orbit, heading 090, fuel 120 t",
            )
        }

        @Test
        fun `logs the restore`() {
            underTest.save()
            log.clear()

            underTest.restoreLast()

            assertThat(log).containsExactly("Recorder: course restored")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a restore before any save`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.restoreLast() }
                .withMessage("No saved course to restore")
        }

        @Test
        fun `rejects a restore once every snapshot is used`() {
            underTest.save()
            underTest.restoreLast()

            assertThatIllegalStateException()
                .isThrownBy { underTest.restoreLast() }
                .withMessage("No saved course to restore")
        }
    }
}
