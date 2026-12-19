package spaceport.patterns.factorymethod;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.factorymethod.ShipyardFixtures.aShip;
import static spaceport.patterns.factorymethod.ShipyardFixtures.aShipyard;
import static spaceport.patterns.factorymethod.ShipyardFixtures.anyShip;

import java.util.ArrayList;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipyardTest {

    @Nested
    class OnDelivery {

        @Test
        void assemblesTestsAndFuelsTheShipItBuilds() {
            var steps = new ArrayList<String>();
            var underTest = aShipyard("Tycho shipyard", aShip("Test hull", "checked for leaks"), steps::add);

            underTest.deliver();

            assertThat(steps).containsExactly(
                    "Tycho shipyard: assembling Test hull",
                    "Tycho shipyard: testing Test hull, checked for leaks",
                    "Tycho shipyard: Test hull fuelled and delivered");
        }

        @Test
        void returnsTheShipItBuilds() {
            var built = anyShip();
            var underTest = aShipyard("Tycho shipyard", built, step -> { });

            assertThat(underTest.deliver()).isSameAs(built);
        }
    }
}
