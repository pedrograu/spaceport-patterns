package spaceport.patterns.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.adapter.TelemetryFixtures.anyReading;

import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class TelemetrySourceContractTest {

    static Stream<Named<TelemetrySource>> sources() {
        return Stream.of(
                Named.of("ShipComputer", new ShipComputer("any-ship", 50, 500)),
                Named.of("LegacyProbeAdapter", new LegacyProbeAdapter(new LegacyProbe("any-ship", "FUEL=50;TEMP=227"))));
    }

    @ParameterizedTest
    @MethodSource("sources")
    void reportsTheReadingOfItsShip(TelemetrySource underTest) {
        assertThat(underTest.reading()).isEqualTo(anyReading());
    }

    @ParameterizedTest
    @MethodSource("sources")
    void givesTheSameReadingWhenAskedTwice(TelemetrySource underTest) {
        assertThat(underTest.reading()).isEqualTo(underTest.reading());
    }
}
