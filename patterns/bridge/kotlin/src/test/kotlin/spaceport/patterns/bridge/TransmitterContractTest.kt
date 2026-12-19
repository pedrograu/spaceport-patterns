package spaceport.patterns.bridge

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class TransmitterContractTest {

    @ParameterizedTest
    @MethodSource("transmitters")
    fun `puts one line on the channel per message`(transmitter: ((String) -> Unit) -> Transmitter) {
        val channel = mutableListOf<String>()
        val underTest = transmitter { channel += it }

        underTest.send("POSITION Swift: near Mars")
        underTest.send("MAYDAY Swift: hull breach")

        assertThat(channel).hasSize(2)
    }

    @ParameterizedTest
    @MethodSource("transmitters")
    fun `delivers the text unchanged`(transmitter: ((String) -> Unit) -> Transmitter) {
        val channel = mutableListOf<String>()
        val underTest = transmitter { channel += it }

        underTest.send("MAYDAY Swift: hull breach")

        assertThat(channel.first()).endsWith("] MAYDAY Swift: hull breach")
    }

    companion object {

        @JvmStatic
        fun transmitters(): Stream<Named<((String) -> Unit) -> Transmitter>> = Stream.of(
            Named.of("RadioTransmitter") { channel -> RadioTransmitter(channel) },
            Named.of("LaserTransmitter") { channel -> LaserTransmitter("Tycho", channel) },
        )
    }
}
