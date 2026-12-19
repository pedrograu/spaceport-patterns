package spaceport.patterns.bridge;

import java.util.ArrayList;
import java.util.List;

final class BeaconFixtures {

    private BeaconFixtures() {
    }

    static RecordingTransmitter aRecordingTransmitter() {
        return new RecordingTransmitter();
    }

    static Transmitter anyTransmitter() {
        return text -> {
        };
    }

    static PositionBeacon aPositionBeacon(Transmitter transmitter) {
        return new PositionBeacon("any-ship", "any-position", transmitter);
    }

    static DistressBeacon aDistressBeacon(Transmitter transmitter) {
        return new DistressBeacon("any-ship", "any-problem", transmitter);
    }

    static final class RecordingTransmitter implements Transmitter {

        private final List<String> sent = new ArrayList<>();

        @Override
        public void send(String text) {
            sent.add(text);
        }

        List<String> sent() {
            return sent;
        }
    }
}
