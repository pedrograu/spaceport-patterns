package spaceport.patterns.bridge

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PositionBeaconTest {

    @Nested
    inner class OnSuccess {

        @Test
        fun `sends the ship and its position`() {
            val transmitter = aRecordingTransmitter()
            val underTest = aPositionBeacon(transmitter, ship = "Swift", position = "2 days out of Luna")

            underTest.broadcast()

            assertThat(transmitter.sent).containsExactly("POSITION Swift: 2 days out of Luna")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a blank ship name`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aPositionBeacon(ship = " ") }
                .withMessage("A beacon needs a ship name")
        }

        @Test
        fun `rejects a blank position`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aPositionBeacon(position = "") }
                .withMessage("A position beacon needs a position")
        }
    }
}
