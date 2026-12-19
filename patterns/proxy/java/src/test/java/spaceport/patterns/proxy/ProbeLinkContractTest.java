package spaceport.patterns.proxy;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.proxy.ProbeFixtures.aProbeStatus;
import static spaceport.patterns.proxy.ProbeFixtures.aRemoteProbe;

import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ProbeLinkContractTest {

    static Stream<Named<Function<RemoteProbe, ProbeLink>>> links() {
        return Stream.of(
                Named.of("RemoteProbe", probe -> probe),
                Named.of("CachingProbeLink", probe -> new CachingProbeLink(probe, () -> 0, 60)));
    }

    @ParameterizedTest
    @MethodSource("links")
    void returnsTheStatusTheProbeHolds(Function<RemoteProbe, ProbeLink> linkTo) {
        var readings = aProbeStatus().probe("Lantern").fuelPercent(82).hullCelsius(-40).build();
        var underTest = linkTo.apply(aRemoteProbe(readings));

        assertThat(underTest.status()).isEqualTo(readings);
    }

    @ParameterizedTest
    @MethodSource("links")
    void reachesTheProbeForTheFirstRequest(Function<RemoteProbe, ProbeLink> linkTo) {
        var probe = aRemoteProbe(aProbeStatus().build());
        var underTest = linkTo.apply(probe);

        underTest.status();

        assertThat(probe.roundTrips()).isEqualTo(1);
    }
}
