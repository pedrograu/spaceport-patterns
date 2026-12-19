package spaceport.patterns.bridge

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class TransmittersTest {

    @Nested
    inner class Radio {

        @Test
        fun `broadcasts to all ships in range`() {
            val channel = mutableListOf<String>()
            val underTest = RadioTransmitter { channel += it }

            underTest.send("POSITION Swift: near Mars")

            assertThat(channel).containsExactly("[radio, all ships in range] POSITION Swift: near Mars")
        }
    }

    @Nested
    inner class Laser {

        @Test
        fun `aims the message at its target`() {
            val channel = mutableListOf<String>()
            val underTest = LaserTransmitter("Tycho") { channel += it }

            underTest.send("MAYDAY Swift: hull breach")

            assertThat(channel).containsExactly("[laser to Tycho] MAYDAY Swift: hull breach")
        }

        @Test
        fun `rejects a blank target`() {
            assertThatIllegalArgumentException()
                .isThrownBy { LaserTransmitter(" ") { } }
                .withMessage("A laser transmitter needs a target")
        }
    }
}
