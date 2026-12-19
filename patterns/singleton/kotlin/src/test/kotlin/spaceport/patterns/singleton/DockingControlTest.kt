package spaceport.patterns.singleton

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class DockingControlTest {

    private val underTest = DockingControl()

    @Test
    fun `reads the time launch control advanced`() {
        val before = MissionClock.elapsedSeconds

        LaunchControl().burn(30)

        assertThat(underTest.missionTime()).isEqualTo("T+${before + 30} s")
    }

    @Test
    fun `shares its clock with launch control`() {
        assertThat(underTest.clock).isSameAs(LaunchControl().clock)
    }
}
