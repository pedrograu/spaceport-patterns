package spaceport.patterns.proxy

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class ProbeLinkContractTest {

    @ParameterizedTest
    @MethodSource("links")
    fun `returns the status the probe holds`(linkTo: (RemoteProbe) -> ProbeLink) {
        val readings = aProbeStatus(probe = "Lantern", fuelPercent = 82, hullCelsius = -40)
        val underTest = linkTo(aRemoteProbe(readings))

        assertThat(underTest.status()).isEqualTo(readings)
    }

    @ParameterizedTest
    @MethodSource("links")
    fun `reaches the probe for the first request`(linkTo: (RemoteProbe) -> ProbeLink) {
        val probe = aRemoteProbe()
        val underTest = linkTo(probe)

        underTest.status()

        assertThat(probe.roundTrips).isEqualTo(1)
    }

    companion object {

        @JvmStatic
        fun links(): Stream<Named<(RemoteProbe) -> ProbeLink>> = Stream.of(
            Named.of("RemoteProbe") { probe -> probe },
            Named.of("CachingProbeLink") { probe -> CachingProbeLink(probe, { 0L }, windowSeconds = 60) },
        )
    }
}
