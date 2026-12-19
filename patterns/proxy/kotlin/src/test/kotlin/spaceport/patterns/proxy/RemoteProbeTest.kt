package spaceport.patterns.proxy

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RemoteProbeTest {

    @Test
    fun `returns the readings on board`() {
        val readings = aProbeStatus(fuelPercent = 82, hullCelsius = -40)
        val underTest = RemoteProbe(readings)

        assertThat(underTest.status()).isEqualTo(readings)
    }

    @Test
    fun `returns the latest readings after an update`() {
        val underTest = RemoteProbe(anyProbeStatus())
        val latest = aProbeStatus(fuelPercent = 81)

        underTest.readings = latest

        assertThat(underTest.status()).isEqualTo(latest)
    }

    @Test
    fun `makes one round trip per status request`() {
        val underTest = RemoteProbe(anyProbeStatus())

        repeat(3) { underTest.status() }

        assertThat(underTest.roundTrips).isEqualTo(3)
    }
}
