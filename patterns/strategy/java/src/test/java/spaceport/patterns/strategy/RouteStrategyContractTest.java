package spaceport.patterns.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.strategy.RouteFixtures.aRoute;
import static spaceport.patterns.strategy.RouteFixtures.anyRoute;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class RouteStrategyContractTest {

    static Stream<Named<RouteStrategy>> strategies() {
        return Stream.of(
                Named.of("FastestRoute", new FastestRoute()),
                Named.of("FuelEfficientRoute", new FuelEfficientRoute()),
                Named.of("SafestRoute", new SafestRoute()));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void choosesOneOfTheCandidates(RouteStrategy underTest) {
        var candidates = List.of(
                aRoute().name("Direct burn").travelDays(70).fuelTonnes(900).risk(Risk.MEDIUM).build(),
                aRoute().name("Venus flyby").travelDays(180).fuelTonnes(250).risk(Risk.HIGH).build(),
                aRoute().name("Hohmann transfer").travelDays(260).fuelTonnes(400).risk(Risk.LOW).build());

        assertThat(candidates).contains(underTest.choose(candidates));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void choosesTheOnlyCandidateWhenThereIsOne(RouteStrategy underTest) {
        var only = anyRoute();

        assertThat(underTest.choose(List.of(only))).isEqualTo(only);
    }
}
