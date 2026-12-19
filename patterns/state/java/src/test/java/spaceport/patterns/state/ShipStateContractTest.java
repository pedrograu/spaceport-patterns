package spaceport.patterns.state;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.state.ShipFixtures.anyShip;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ShipStateContractTest {

    private static final List<BiFunction<ShipState, Ship, ShipState>> ACTIONS = List.of(
            ShipState::launch,
            ShipState::reachOrbit,
            ShipState::beginLanding,
            ShipState::touchDown);

    static Stream<Named<ShipState>> states() {
        return Stream.of(
                Named.of("Docked", new Docked()),
                Named.of("Launching", new Launching()),
                Named.of("InOrbit", new InOrbit()),
                Named.of("Landing", new Landing()));
    }

    @ParameterizedTest
    @MethodSource("states")
    void allowsExactlyOneAction(ShipState underTest) {
        var allowed = ACTIONS.stream().filter(action -> isAllowed(underTest, action)).count();

        assertThat(allowed).isEqualTo(1);
    }

    @ParameterizedTest
    @MethodSource("states")
    void leadsToADifferentState(ShipState underTest) {
        var next = ACTIONS.stream()
                .filter(action -> isAllowed(underTest, action))
                .map(action -> action.apply(underTest, anyShip()))
                .findFirst()
                .orElseThrow();

        assertThat(next.status()).isNotEqualTo(underTest.status());
    }

    private static boolean isAllowed(ShipState state, BiFunction<ShipState, Ship, ShipState> action) {
        try {
            action.apply(state, anyShip());
            return true;
        } catch (IllegalStateException rejected) {
            return false;
        }
    }
}
