package spaceport.patterns.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.strategy.RouteFixtures.aRoute;

import java.util.List;
import org.junit.jupiter.api.Test;

class FuelEfficientRouteTest {

    private final RouteStrategy underTest = new FuelEfficientRoute();

    @Test
    void choosesTheRouteThatBurnsTheLeastFuel() {
        var chosen = underTest.choose(List.of(
                aRoute().name("Direct burn").fuelTonnes(900).build(),
                aRoute().name("Venus flyby").fuelTonnes(250).build(),
                aRoute().name("Hohmann transfer").fuelTonnes(400).build()));

        assertThat(chosen.name()).isEqualTo("Venus flyby");
    }
}
