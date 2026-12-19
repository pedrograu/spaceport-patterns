package spaceport.patterns.factorymethod;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ShipyardContractTest {

    static Stream<Named<Function<Consumer<String>, Shipyard>>> shipyards() {
        return Stream.of(
                Named.of("MarsShipyard", MarsShipyard::new),
                Named.of("EuropaShipyard", EuropaShipyard::new));
    }

    @ParameterizedTest
    @MethodSource("shipyards")
    void assemblesTestsAndFuelsInThatOrder(Function<Consumer<String>, Shipyard> shipyard) {
        var steps = new ArrayList<String>();
        var underTest = shipyard.apply(steps::add);

        var ship = underTest.deliver();

        assertThat(steps).satisfiesExactly(
                step -> assertThat(step).endsWith("assembling " + ship.name()),
                step -> assertThat(step).endsWith("testing " + ship.name() + ", " + ship.feature()),
                step -> assertThat(step).endsWith(ship.name() + " fuelled and delivered"));
    }

    @ParameterizedTest
    @MethodSource("shipyards")
    void buildsANewShipForEveryDelivery(Function<Consumer<String>, Shipyard> shipyard) {
        var underTest = shipyard.apply(step -> { });

        assertThat(underTest.deliver()).isNotSameAs(underTest.deliver());
    }
}
