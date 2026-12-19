package spaceport.patterns.bridge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.bridge.BeaconFixtures.aRecordingTransmitter;
import static spaceport.patterns.bridge.BeaconFixtures.anyTransmitter;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DistressBeaconTest {

    @Nested
    class OnSuccess {

        @Test
        void sendsAMaydayWithTheShipAndItsProblem() {
            var transmitter = aRecordingTransmitter();
            var underTest = new DistressBeacon("Swift", "hull breach", transmitter);

            underTest.broadcast();

            assertThat(transmitter.sent()).containsExactly("MAYDAY Swift: hull breach");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsABlankShipName() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new DistressBeacon("", "any-problem", anyTransmitter()))
                    .withMessage("A beacon needs a ship name");
        }

        @Test
        void rejectsABlankProblem() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new DistressBeacon("any-ship", " ", anyTransmitter()))
                    .withMessage("A distress beacon needs a problem");
        }
    }
}
