package spaceport.patterns.bridge

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class BeaconContractTest {

    @ParameterizedTest
    @MethodSource("beacons")
    fun `sends one message per broadcast`(beacon: (Transmitter) -> Beacon) {
        val transmitter = aRecordingTransmitter()
        val underTest = beacon(transmitter)

        underTest.broadcast()
        underTest.broadcast()

        assertThat(transmitter.sent).hasSize(2)
    }

    @ParameterizedTest
    @MethodSource("beacons")
    fun `sends through the new transmitter after a switch`(beacon: (Transmitter) -> Beacon) {
        val laser = aRecordingTransmitter()
        val underTest = beacon(aRecordingTransmitter())

        underTest.transmitter = laser
        underTest.broadcast()

        assertThat(laser.sent).hasSize(1)
    }

    @ParameterizedTest
    @MethodSource("beacons")
    fun `sends nothing through the old transmitter after a switch`(beacon: (Transmitter) -> Beacon) {
        val radio = aRecordingTransmitter()
        val underTest = beacon(radio)

        underTest.transmitter = aRecordingTransmitter()
        underTest.broadcast()

        assertThat(radio.sent).isEmpty()
    }

    companion object {

        @JvmStatic
        fun beacons(): Stream<Named<(Transmitter) -> Beacon>> = Stream.of(
            Named.of("PositionBeacon") { transmitter -> aPositionBeacon(transmitter) },
            Named.of("DistressBeacon") { transmitter -> aDistressBeacon(transmitter) },
        )
    }
}
