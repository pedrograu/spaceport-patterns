package spaceport.patterns.bridge

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class DistressBeaconTest {

    @Nested
    inner class OnSuccess {

        @Test
        fun `sends a mayday with the ship and its problem`() {
            val transmitter = aRecordingTransmitter()
            val underTest = aDistressBeacon(transmitter, ship = "Swift", problem = "hull breach")

            underTest.broadcast()

            assertThat(transmitter.sent).containsExactly("MAYDAY Swift: hull breach")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a blank ship name`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aDistressBeacon(ship = "") }
                .withMessage("A beacon needs a ship name")
        }

        @Test
        fun `rejects a blank problem`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aDistressBeacon(problem = " ") }
                .withMessage("A distress beacon needs a problem")
        }
    }
}
