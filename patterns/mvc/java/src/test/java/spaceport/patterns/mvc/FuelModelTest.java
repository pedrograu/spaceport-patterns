package spaceport.patterns.mvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.mvc.DashboardFixtures.aModel;
import static spaceport.patterns.mvc.DashboardFixtures.aShip;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class FuelModelTest {

    private final FuelModel underTest = aModel(
            aShip().name("Swift").fuelPercent(40).priority(1).build(),
            aShip().name("Ore Mule").fuelPercent(35).priority(2).build());

    @Nested
    class OnSuccess {

        @Test
        void listsTheShipsInTheOrderTheyWereGiven() {
            assertThat(underTest.ships()).extracting(ShipStatus::name).containsExactly("Swift", "Ore Mule");
        }

        @Test
        void fillsTheTankWhenRefuelling() {
            underTest.refuel("Ore Mule");

            assertThat(underTest.ship("Ore Mule").fuelPercent()).isEqualTo(100);
        }

        @Test
        void movesTheShipOneStepUpWhenRaisingItsPriority() {
            underTest.raisePriority("Ore Mule");

            assertThat(underTest.ship("Ore Mule").priority()).isEqualTo(1);
        }
    }

    @Nested
    class WhenSubscribed {

        private final List<String> calls = new ArrayList<>();

        @Test
        void notifiesTheListenerAfterARefuel() {
            underTest.subscribe(() -> calls.add("changed"));

            underTest.refuel("Swift");

            assertThat(calls).containsExactly("changed");
        }

        @Test
        void notifiesTheListenerAfterAPriorityChange() {
            underTest.subscribe(() -> calls.add("changed"));

            underTest.raisePriority("Ore Mule");

            assertThat(calls).containsExactly("changed");
        }

        @Test
        void letsTheListenerReadTheNewState() {
            var seen = new ArrayList<Integer>();
            underTest.subscribe(() -> seen.add(underTest.ship("Swift").fuelPercent()));

            underTest.refuel("Swift");

            assertThat(seen).containsExactly(100);
        }

        @Test
        void staysSilentWhenAChangeIsRejected() {
            underTest.subscribe(() -> calls.add("changed"));

            assertThatIllegalArgumentException().isThrownBy(() -> underTest.raisePriority("Swift"));

            assertThat(calls).isEmpty();
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAnUnknownShip() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.refuel("Lookout"))
                    .withMessage("Unknown ship: Lookout");
        }

        @Test
        void rejectsRaisingAShipAlreadyAtTheTop() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.raisePriority("Swift"))
                    .withMessage("Swift already has priority 1");
        }

        @Test
        void rejectsTheSameShipTrackedTwice() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aModel(aShip().name("Swift").build(), aShip().name("Swift").build()))
                    .withMessage("Ship tracked twice: Swift");
        }
    }
}
