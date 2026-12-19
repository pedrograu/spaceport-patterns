package spaceport.patterns.composite;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.composite.FleetFixtures.aModule;
import static spaceport.patterns.composite.FleetFixtures.anyModule;

import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class FleetPartContractTest {

    static Stream<Named<FleetPart>> parts() {
        return Stream.of(
                Named.of("ShipModule", anyModule()),
                Named.of("Ship", new Ship("Swift", aModule("Engine", 60), aModule("Comms", 10))),
                Named.of("empty Squadron", new Squadron("Lunar Freight")),
                Named.of("nested Squadron", new Squadron("Orbital Freight",
                        new Squadron("Lunar Freight", new Ship("Swift", anyModule())),
                        anyModule())));
    }

    @ParameterizedTest
    @MethodSource("parts")
    void startsItsDescriptionWithItsNameAndMass(FleetPart underTest) {
        assertThat(underTest.describe().getFirst())
                .isEqualTo(underTest.name() + ": " + underTest.massTonnes() + " t");
    }

    @ParameterizedTest
    @MethodSource("parts")
    void indentsEveryLineAfterTheFirst(FleetPart underTest) {
        assertThat(underTest.describe().subList(1, underTest.describe().size()))
                .allSatisfy(line -> assertThat(line).startsWith("  "));
    }

    @ParameterizedTest
    @MethodSource("parts")
    void neverWeighsLessThanNothing(FleetPart underTest) {
        assertThat(underTest.massTonnes()).isNotNegative();
    }
}
