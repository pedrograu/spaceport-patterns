package spaceport.patterns.mvc;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.mvc.DashboardFixtures.aModel;
import static spaceport.patterns.mvc.DashboardFixtures.aShip;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TrainingControllerTest {

    private final ShipStatus oreMule = aShip().name("Ore Mule").fuelPercent(35).priority(2).build();
    private final FuelModel model = aModel(oreMule);
    private final List<String> log = new ArrayList<>();
    private final DashboardController underTest = new TrainingController(model, log::add);

    @Nested
    class WhenRefuelling {

        @Test
        void logsWhatItWouldDo() {
            underTest.refuel("Ore Mule");

            assertThat(log).containsExactly("training: would refuel Ore Mule from 35%");
        }

        @Test
        void leavesTheModelUnchanged() {
            underTest.refuel("Ore Mule");

            assertThat(model.ship("Ore Mule")).isEqualTo(oreMule);
        }
    }

    @Nested
    class WhenRaisingThePriority {

        @Test
        void logsWhatItWouldDo() {
            underTest.raisePriority("Ore Mule");

            assertThat(log).containsExactly("training: would raise the priority of Ore Mule from 2");
        }

        @Test
        void leavesTheModelUnchanged() {
            underTest.raisePriority("Ore Mule");

            assertThat(model.ship("Ore Mule")).isEqualTo(oreMule);
        }
    }
}
