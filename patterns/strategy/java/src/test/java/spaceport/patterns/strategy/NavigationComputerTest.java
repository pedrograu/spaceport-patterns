package spaceport.patterns.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.strategy.Place.EUROPA;
import static spaceport.patterns.strategy.Place.LUNA;
import static spaceport.patterns.strategy.Place.MARS;
import static spaceport.patterns.strategy.RouteFixtures.aRoute;
import static spaceport.patterns.strategy.RouteFixtures.aStarChart;
import static spaceport.patterns.strategy.RouteFixtures.anyRoute;

import java.util.ArrayList;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class NavigationComputerTest {

    @Nested
    class OnSuccess {

        @Test
        void offersTheStrategyOnlyTheRoutesBetweenThePlaces() {
            var offered = new ArrayList<Route>();
            var underTest = new NavigationComputer(
                    aStarChart(
                            aRoute().name("Direct burn").from(LUNA).to(MARS).build(),
                            aRoute().name("Ice run").from(LUNA).to(EUROPA).build(),
                            aRoute().name("Hohmann transfer").from(LUNA).to(MARS).build()),
                    candidates -> {
                        offered.addAll(candidates);
                        return candidates.getFirst();
                    });

            underTest.plot(LUNA, MARS);

            assertThat(offered).extracting(Route::name).containsExactly("Direct burn", "Hohmann transfer");
        }

        @Test
        void returnsTheRouteTheStrategyChooses() {
            var underTest = new NavigationComputer(
                    aStarChart(
                            aRoute().name("Direct burn").build(),
                            aRoute().name("Hohmann transfer").build()),
                    candidates -> candidates.getLast());

            var plotted = underTest.plot(LUNA, MARS);

            assertThat(plotted.name()).isEqualTo("Hohmann transfer");
        }

        @Test
        void usesTheNewStrategyAfterASwitch() {
            var underTest = new NavigationComputer(
                    aStarChart(
                            aRoute().name("Direct burn").travelDays(70).risk(Risk.MEDIUM).build(),
                            aRoute().name("Hohmann transfer").travelDays(260).risk(Risk.LOW).build()),
                    new FastestRoute());

            underTest.switchTo(new SafestRoute());
            var plotted = underTest.plot(LUNA, MARS);

            assertThat(plotted.name()).isEqualTo("Hohmann transfer");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAJourneyWithNoKnownRoute() {
            var underTest = new NavigationComputer(aStarChart(anyRoute()), new FastestRoute());

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.plot(MARS, EUROPA))
                    .withMessage("No route from MARS to EUROPA");
        }
    }
}
