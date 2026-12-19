package spaceport.patterns.mediator;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.mediator.DockingFixtures.aDockingControl;
import static spaceport.patterns.mediator.DockingFixtures.aPad;
import static spaceport.patterns.mediator.DockingFixtures.aTug;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ShipTest {

    private final List<String> log = new ArrayList<>();
    private final DockingControl control = aDockingControl().pads(aPad("Pad 1")).tugs(aTug("Tug 1")).log(log::add).build();
    private final Ship underTest = new Ship("Swift", control);

    @Test
    void asksDockingControlToDock() {
        underTest.requestDocking();

        assertThat(log).containsExactly("Swift asks to dock", "Swift docks at Pad 1, guided by Tug 1");
    }

    @Test
    void tellsDockingControlWhenItDeparts() {
        underTest.requestDocking();

        underTest.depart();

        assertThat(log).last().isEqualTo("Swift leaves Pad 1 with Tug 1");
    }
}
