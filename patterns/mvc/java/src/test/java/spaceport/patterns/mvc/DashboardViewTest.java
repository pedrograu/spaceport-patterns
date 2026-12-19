package spaceport.patterns.mvc;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.mvc.DashboardFixtures.aModel;
import static spaceport.patterns.mvc.DashboardFixtures.aShip;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DashboardViewTest {

    private final FuelModel model = aModel(
            aShip().name("Swift").fuelPercent(40).priority(1).build(),
            aShip().name("Ore Mule").fuelPercent(35).priority(2).build());
    private final List<String> screen = new ArrayList<>();
    private final List<String> pressed = new ArrayList<>();
    private final DashboardController recording = new DashboardController() {
        @Override
        public void refuel(String ship) {
            pressed.add("refuel " + ship);
        }

        @Override
        public void raisePriority(String ship) {
            pressed.add("raise " + ship);
        }
    };

    @Nested
    class AsAComposite {

        @Test
        void rendersEveryPanelInOrder() {
            var underTest = new DashboardView(model, recording, screen::add,
                    new SummaryPanel(), new ShipPanel("Swift"), new ShipPanel("Ore Mule"));

            assertThat(underTest.render(model.ships())).containsExactly(
                    "Fuel dashboard | low on fuel: 2 of 2",
                    "Swift    |  40% fuel | priority 1",
                    "Ore Mule |  35% fuel | priority 2");
        }

        @Test
        void rendersADashboardNestedInsideAnother() {
            var inner = new DashboardView(model, recording, screen::add, new ShipPanel("Ore Mule"));
            var underTest = new DashboardView(model, recording, screen::add, new SummaryPanel(), inner);

            assertThat(underTest.render(model.ships())).containsExactly(
                    "Fuel dashboard | low on fuel: 2 of 2",
                    "Ore Mule |  35% fuel | priority 2");
        }

        @Test
        void rendersNothingWithoutPanels() {
            var underTest = new DashboardView(model, recording, screen::add);

            assertThat(underTest.render(model.ships())).isEmpty();
        }
    }

    @Nested
    class AsAnObserver {

        private final DashboardView underTest = new DashboardView(model, recording, screen::add, new ShipPanel("Swift"));

        @Test
        void drawsTheModelOnTheScreen() {
            underTest.draw();

            assertThat(screen).containsExactly("Swift    |  40% fuel | priority 1");
        }

        @Test
        void redrawsWhenTheModelChanges() {
            model.subscribe(underTest);

            model.refuel("Swift");

            assertThat(screen).containsExactly("Swift    | 100% fuel | priority 1");
        }
    }

    @Nested
    class WhenTheOperatorPressesAButton {

        private final DashboardView underTest = new DashboardView(model, recording, screen::add);

        @Test
        void passesARefuelToTheController() {
            underTest.refuelPressed("Swift");

            assertThat(pressed).containsExactly("refuel Swift");
        }

        @Test
        void passesAPriorityRaiseToTheController() {
            underTest.raisePriorityPressed("Ore Mule");

            assertThat(pressed).containsExactly("raise Ore Mule");
        }

        @Test
        void usesTheNewControllerAfterASwitch() {
            var log = new ArrayList<String>();
            underTest.useController(new TrainingController(model, log::add));

            underTest.refuelPressed("Swift");

            assertThat(pressed).isEmpty();
            assertThat(log).hasSize(1);
        }
    }
}
