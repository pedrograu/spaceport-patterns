package spaceport.patterns.mvc;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.mvc.DashboardFixtures.aModel;
import static spaceport.patterns.mvc.DashboardFixtures.aShip;

import org.junit.jupiter.api.Test;

class LiveControllerTest {

    private final FuelModel model = aModel(aShip().name("Ore Mule").fuelPercent(35).priority(2).build());
    private final DashboardController underTest = new LiveController(model);

    @Test
    void refuelsTheShipInTheModel() {
        underTest.refuel("Ore Mule");

        assertThat(model.ship("Ore Mule").fuelPercent()).isEqualTo(100);
    }

    @Test
    void raisesThePriorityInTheModel() {
        underTest.raisePriority("Ore Mule");

        assertThat(model.ship("Ore Mule").priority()).isEqualTo(1);
    }
}
