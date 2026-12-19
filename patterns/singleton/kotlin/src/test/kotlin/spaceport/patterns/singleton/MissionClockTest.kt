package spaceport.patterns.singleton

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class MissionClockTest {

    private val underTest = MissionClock

    @Nested
    inner class OnSuccess {

        @Test
        fun `adds the advance to the elapsed time`() {
            val before = underTest.elapsedSeconds

            underTest.advance(30)

            assertThat(underTest.elapsedSeconds).isEqualTo(before + 30)
        }

        @Test
        fun `reads the elapsed time as mission time`() {
            underTest.advance(15)

            assertThat(underTest.reading()).isEqualTo("T+${underTest.elapsedSeconds} s")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a negative advance`() {
            assertThatIllegalArgumentException()
                .isThrownBy { underTest.advance(-1) }
                .withMessage("The mission clock cannot run backwards")
        }

        @Test
        fun `keeps the elapsed time after a rejected advance`() {
            val before = underTest.elapsedSeconds

            assertThatIllegalArgumentException().isThrownBy { underTest.advance(-1) }

            assertThat(underTest.elapsedSeconds).isEqualTo(before)
        }
    }
}
