package spaceport.patterns.mvc;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.mvc.DashboardFixtures.aShip;

import org.junit.jupiter.api.Test;

class ShipStatusTest {

    @Test
    void rejectsFuelBelowEmpty() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> aShip().fuelPercent(-1).build())
                .withMessage("Fuel must be between 0 and 100%: -1%");
    }

    @Test
    void rejectsFuelAboveFull() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> aShip().fuelPercent(101).build())
                .withMessage("Fuel must be between 0 and 100%: 101%");
    }

    @Test
    void rejectsAPriorityBelowOne() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> aShip().priority(0).build())
                .withMessage("Priority must be at least 1: 0");
    }
}
