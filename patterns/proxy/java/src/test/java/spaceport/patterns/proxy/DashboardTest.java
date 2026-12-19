package spaceport.patterns.proxy;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.proxy.ProbeFixtures.aProbeStatus;

import org.junit.jupiter.api.Test;

class DashboardTest {

    @Test
    void showsTheProbeFuelAndHullTemperature() {
        var underTest = new Dashboard(() -> aProbeStatus().probe("Lantern").fuelPercent(82).hullCelsius(-40).build());

        assertThat(underTest.refresh()).isEqualTo("Lantern: fuel 82%, hull -40 C");
    }
}
