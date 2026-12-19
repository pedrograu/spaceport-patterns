package spaceport.patterns.singleton

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LaunchControlTest {

    private val underTest = LaunchControl()

    @Test
    fun `advances the mission clock by the burn`() {
        val before = MissionClock.elapsedSeconds

        underTest.burn(30)

        assertThat(MissionClock.elapsedSeconds).isEqualTo(before + 30)
    }
}
