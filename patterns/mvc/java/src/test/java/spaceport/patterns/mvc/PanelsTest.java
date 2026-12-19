package spaceport.patterns.mvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.mvc.DashboardFixtures.aShip;

import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PanelsTest {

    @Nested
    class ShipPanelForAKnownShip {

        private final Panel underTest = new ShipPanel("Ore Mule");

        @Test
        void showsOnlyItsShip() {
            var lines = underTest.render(List.of(
                    aShip().name("Swift").fuelPercent(100).priority(1).build(),
                    aShip().name("Ore Mule").fuelPercent(35).priority(2).build()));

            assertThat(lines).containsExactly("Ore Mule |  35% fuel | priority 2");
        }
    }

    @Nested
    class ShipPanelForAnUnknownShip {

        private final Panel underTest = new ShipPanel("Lookout");

        @Test
        void rejectsTheShip() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.render(List.of(aShip().name("Swift").build())))
                    .withMessage("Unknown ship: Lookout");
        }
    }

    @Nested
    class SummaryPanelLines {

        private final Panel underTest = new SummaryPanel();

        @Test
        void countsTheShipsBelowHalfATank() {
            var lines = underTest.render(List.of(
                    aShip().fuelPercent(40).build(),
                    aShip().fuelPercent(35).build(),
                    aShip().fuelPercent(80).build()));

            assertThat(lines).containsExactly("Fuel dashboard | low on fuel: 2 of 3");
        }

        @Test
        void doesNotCountAShipAtExactlyHalfATank() {
            var lines = underTest.render(List.of(aShip().fuelPercent(50).build()));

            assertThat(lines).containsExactly("Fuel dashboard | low on fuel: 0 of 1");
        }
    }
}
