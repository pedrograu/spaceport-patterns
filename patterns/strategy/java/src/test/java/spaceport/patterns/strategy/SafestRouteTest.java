package spaceport.patterns.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.strategy.RouteFixtures.aRoute;

import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SafestRouteTest {

    private final RouteStrategy underTest = new SafestRoute();

    @Nested
    class WhenRisksDiffer {

        @Test
        void choosesTheRouteWithTheLowestRisk() {
            var chosen = underTest.choose(List.of(
                    aRoute().name("Venus flyby").risk(Risk.HIGH).build(),
                    aRoute().name("Hohmann transfer").risk(Risk.LOW).build(),
                    aRoute().name("Direct burn").risk(Risk.MEDIUM).build()));

            assertThat(chosen.name()).isEqualTo("Hohmann transfer");
        }
    }

    @Nested
    class WhenRisksTie {

        @Test
        void choosesTheQuickerRoute() {
            var chosen = underTest.choose(List.of(
                    aRoute().name("Long way round").risk(Risk.LOW).travelDays(300).build(),
                    aRoute().name("Hohmann transfer").risk(Risk.LOW).travelDays(260).build()));

            assertThat(chosen.name()).isEqualTo("Hohmann transfer");
        }
    }
}
