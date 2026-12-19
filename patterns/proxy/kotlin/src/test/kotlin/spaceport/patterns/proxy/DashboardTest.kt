package spaceport.patterns.proxy

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class DashboardTest {

    @Test
    fun `shows the probe fuel and hull temperature`() {
        val underTest = Dashboard { aProbeStatus(probe = "Lantern", fuelPercent = 82, hullCelsius = -40) }

        assertThat(underTest.refresh()).isEqualTo("Lantern: fuel 82%, hull -40 C")
    }
}
