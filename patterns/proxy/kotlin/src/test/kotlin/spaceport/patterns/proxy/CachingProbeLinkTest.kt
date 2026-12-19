package spaceport.patterns.proxy

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class CachingProbeLinkTest {

    private val first = aProbeStatus(fuelPercent = 82)
    private val later = aProbeStatus(fuelPercent = 81)
    private val probe = aRemoteProbe(first)
    private var now = 0L
    private val underTest = CachingProbeLink(probe, { now }, windowSeconds = 60)

    @Nested
    inner class OnTheFirstRequest {

        @Test
        fun `asks the probe`() {
            underTest.status()

            assertThat(probe.roundTrips).isEqualTo(1)
        }

        @Test
        fun `returns the probe status`() {
            assertThat(underTest.status()).isEqualTo(first)
        }
    }

    @Nested
    inner class WithinTheWindow {

        @Test
        fun `does not ask the probe again`() {
            underTest.status()
            now = 59

            underTest.status()

            assertThat(probe.roundTrips).isEqualTo(1)
        }

        @Test
        fun `returns the cached status even if the probe changed`() {
            underTest.status()
            probe.readings = later
            now = 59

            assertThat(underTest.status()).isEqualTo(first)
        }
    }

    @Nested
    inner class AfterTheWindow {

        @Test
        fun `asks the probe again`() {
            underTest.status()
            now = 60

            underTest.status()

            assertThat(probe.roundTrips).isEqualTo(2)
        }

        @Test
        fun `returns the new status`() {
            underTest.status()
            probe.readings = later
            now = 60

            assertThat(underTest.status()).isEqualTo(later)
        }

        @Test
        fun `starts a new window from the second request`() {
            underTest.status()
            now = 60
            underTest.status()
            now = 119

            underTest.status()

            assertThat(probe.roundTrips).isEqualTo(2)
        }
    }
}
