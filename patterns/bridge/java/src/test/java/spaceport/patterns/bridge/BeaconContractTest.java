package spaceport.patterns.bridge;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.bridge.BeaconFixtures.aDistressBeacon;
import static spaceport.patterns.bridge.BeaconFixtures.aPositionBeacon;
import static spaceport.patterns.bridge.BeaconFixtures.aRecordingTransmitter;

import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class BeaconContractTest {

    static Stream<Named<Function<Transmitter, Beacon>>> beacons() {
        return Stream.of(
                Named.of("PositionBeacon", BeaconFixtures::aPositionBeacon),
                Named.of("DistressBeacon", BeaconFixtures::aDistressBeacon));
    }

    @ParameterizedTest
    @MethodSource("beacons")
    void sendsOneMessagePerBroadcast(Function<Transmitter, Beacon> beacon) {
        var transmitter = aRecordingTransmitter();
        var underTest = beacon.apply(transmitter);

        underTest.broadcast();
        underTest.broadcast();

        assertThat(transmitter.sent()).hasSize(2);
    }

    @ParameterizedTest
    @MethodSource("beacons")
    void sendsThroughTheNewTransmitterAfterASwitch(Function<Transmitter, Beacon> beacon) {
        var laser = aRecordingTransmitter();
        var underTest = beacon.apply(aRecordingTransmitter());

        underTest.switchTo(laser);
        underTest.broadcast();

        assertThat(laser.sent()).hasSize(1);
    }

    @ParameterizedTest
    @MethodSource("beacons")
    void sendsNothingThroughTheOldTransmitterAfterASwitch(Function<Transmitter, Beacon> beacon) {
        var radio = aRecordingTransmitter();
        var underTest = beacon.apply(radio);

        underTest.switchTo(aRecordingTransmitter());
        underTest.broadcast();

        assertThat(radio.sent()).isEmpty();
    }
}
