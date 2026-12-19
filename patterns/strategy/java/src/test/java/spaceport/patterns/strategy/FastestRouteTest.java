package spaceport.patterns.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.strategy.RouteFixtures.aRoute;

import java.util.List;
import org.junit.jupiter.api.Test;

class FastestRouteTest {

    private final RouteStrategy underTest = new FastestRoute();

    @Test
    void choosesTheRouteWithTheFewestTravelDays() {
        var chosen = underTest.choose(List.of(
                aRoute().name("Hohmann transfer").travelDays(260).build(),
                aRoute().name("Direct burn").travelDays(70).build(),
                aRoute().name("Venus flyby").travelDays(180).build()));

        assertThat(chosen.name()).isEqualTo("Direct burn");
    }
}
