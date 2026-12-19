package spaceport.patterns.proxy;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.proxy.ProbeFixtures.aProbeStatus;
import static spaceport.patterns.proxy.ProbeFixtures.anyProbeStatus;

import org.junit.jupiter.api.Test;

class RemoteProbeTest {

    @Test
    void returnsTheReadingsOnBoard() {
        var readings = aProbeStatus().fuelPercent(82).hullCelsius(-40).build();
        var underTest = new RemoteProbe(readings);

        assertThat(underTest.status()).isEqualTo(readings);
    }

    @Test
    void returnsTheLatestReadingsAfterAnUpdate() {
        var underTest = new RemoteProbe(anyProbeStatus());
        var latest = aProbeStatus().fuelPercent(81).build();

        underTest.updateReadings(latest);

        assertThat(underTest.status()).isEqualTo(latest);
    }

    @Test
    void makesOneRoundTripPerStatusRequest() {
        var underTest = new RemoteProbe(anyProbeStatus());

        underTest.status();
        underTest.status();
        underTest.status();

        assertThat(underTest.roundTrips()).isEqualTo(3);
    }
}
