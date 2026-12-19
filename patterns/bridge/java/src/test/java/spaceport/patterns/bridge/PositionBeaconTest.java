package spaceport.patterns.bridge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.bridge.BeaconFixtures.aRecordingTransmitter;
import static spaceport.patterns.bridge.BeaconFixtures.anyTransmitter;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PositionBeaconTest {

    @Nested
    class OnSuccess {

        @Test
        void sendsTheShipAndItsPosition() {
            var transmitter = aRecordingTransmitter();
            var underTest = new PositionBeacon("Swift", "2 days out of Luna", transmitter);

            underTest.broadcast();

            assertThat(transmitter.sent()).containsExactly("POSITION Swift: 2 days out of Luna");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsABlankShipName() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new PositionBeacon(" ", "any-position", anyTransmitter()))
                    .withMessage("A beacon needs a ship name");
        }

        @Test
        void rejectsABlankPosition() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new PositionBeacon("any-ship", "", anyTransmitter()))
                    .withMessage("A position beacon needs a position");
        }
    }
}
