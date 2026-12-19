package spaceport.patterns.adapter

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class TelemetrySourceContractTest {

    @ParameterizedTest
    @MethodSource("sources")
    fun `reports the reading of its ship`(underTest: TelemetrySource) {
        assertThat(underTest.reading()).isEqualTo(anyReading())
    }

    @ParameterizedTest
    @MethodSource("sources")
    fun `gives the same reading when asked twice`(underTest: TelemetrySource) {
        assertThat(underTest.reading()).isEqualTo(underTest.reading())
    }

    companion object {

        @JvmStatic
        fun sources(): Stream<Named<TelemetrySource>> = Stream.of(
            Named.of("ShipComputer", ShipComputer("any-ship", 50, 500)),
            Named.of("LegacyProbeAdapter", LegacyProbeAdapter(LegacyProbe("any-ship", "FUEL=50;TEMP=227"))),
        )
    }
}
