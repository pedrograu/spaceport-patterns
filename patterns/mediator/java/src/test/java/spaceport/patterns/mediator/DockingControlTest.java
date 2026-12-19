package spaceport.patterns.mediator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static spaceport.patterns.mediator.DockingFixtures.aDockingControl;
import static spaceport.patterns.mediator.DockingFixtures.aPad;
import static spaceport.patterns.mediator.DockingFixtures.aShip;
import static spaceport.patterns.mediator.DockingFixtures.aTug;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DockingControlTest {

    private final List<String> log = new ArrayList<>();

    @Nested
    class WhenAPadAndATugAreFree {

        private final DockingPad pad = aPad("Pad 1");
        private final Tug tug = aTug("Tug 1");
        private final DockingControl underTest = aDockingControl().pads(pad).tugs(tug).log(log::add).build();

        @Test
        void docksTheShipAtThePadWithTheTug() {
            underTest.requestDocking(aShip("Swift", underTest));

            assertThat(log).containsExactly("Swift asks to dock", "Swift docks at Pad 1, guided by Tug 1");
        }

        @Test
        void occupiesThePad() {
            underTest.requestDocking(aShip("Swift", underTest));

            assertThat(pad.isFree()).isFalse();
        }

        @Test
        void assignsTheTug() {
            underTest.requestDocking(aShip("Swift", underTest));

            assertThat(tug.isFree()).isFalse();
        }
    }

    @Nested
    class WhenSomePadsAreTaken {

        @Test
        void docksTheShipAtTheFirstFreePad() {
            var underTest = aDockingControl()
                    .pads(aPad("Pad 1"), aPad("Pad 2"))
                    .tugs(aTug("Tug 1"), aTug("Tug 2"))
                    .log(log::add)
                    .build();
            underTest.requestDocking(aShip("Swift", underTest));

            underTest.requestDocking(aShip("Ore Mule", underTest));

            assertThat(log).last().isEqualTo("Ore Mule docks at Pad 2, guided by Tug 2");
        }
    }

    @Nested
    class WhenNothingIsFree {

        @Test
        void putsTheShipInLineWhenNoPadIsFree() {
            var underTest = aDockingControl().pads(aPad("Pad 1")).tugs(aTug("Tug 1"), aTug("Tug 2")).log(log::add).build();
            underTest.requestDocking(aShip("Swift", underTest));

            underTest.requestDocking(aShip("Ore Mule", underTest));

            assertThat(log).last().isEqualTo("Ore Mule waits in line, position 1");
        }

        @Test
        void putsTheShipInLineWhenNoTugIsFree() {
            var underTest = aDockingControl().pads(aPad("Pad 1"), aPad("Pad 2")).tugs(aTug("Tug 1")).log(log::add).build();
            underTest.requestDocking(aShip("Swift", underTest));

            underTest.requestDocking(aShip("Ore Mule", underTest));

            assertThat(log).last().isEqualTo("Ore Mule waits in line, position 1");
        }

        @Test
        void givesEachWaitingShipItsPlaceInLine() {
            var underTest = aDockingControl().log(log::add).build();
            underTest.requestDocking(aShip("Swift", underTest));
            underTest.requestDocking(aShip("Ore Mule", underTest));

            underTest.requestDocking(aShip("Ice Breaker", underTest));

            assertThat(log).last().isEqualTo("Ice Breaker waits in line, position 2");
        }
    }

    @Nested
    class WhenAShipDeparts {

        private final DockingPad pad = aPad("Pad 1");
        private final Tug tug = aTug("Tug 1");
        private final DockingControl underTest = aDockingControl().pads(pad).tugs(tug).log(log::add).build();
        private final Ship swift = aShip("Swift", underTest);

        @Test
        void freesThePadAndTheTug() {
            underTest.requestDocking(swift);

            underTest.departed(swift);

            assertThat(pad.isFree()).isTrue();
            assertThat(tug.isFree()).isTrue();
        }

        @Test
        void logsTheDeparture() {
            underTest.requestDocking(swift);

            underTest.departed(swift);

            assertThat(log).last().isEqualTo("Swift leaves Pad 1 with Tug 1");
        }

        @Test
        void docksTheNextShipInLine() {
            underTest.requestDocking(swift);
            underTest.requestDocking(aShip("Ore Mule", underTest));

            underTest.departed(swift);

            assertThat(log).last().isEqualTo("Ore Mule docks at Pad 1, guided by Tug 1");
        }

        @Test
        void docksWaitingShipsInTheOrderTheyAsked() {
            var oreMule = aShip("Ore Mule", underTest);
            underTest.requestDocking(swift);
            underTest.requestDocking(oreMule);
            underTest.requestDocking(aShip("Ice Breaker", underTest));

            underTest.departed(swift);
            underTest.departed(oreMule);

            assertThat(log).filteredOn(line -> line.contains(" docks at "))
                    .containsExactly(
                            "Swift docks at Pad 1, guided by Tug 1",
                            "Ore Mule docks at Pad 1, guided by Tug 1",
                            "Ice Breaker docks at Pad 1, guided by Tug 1");
        }
    }

    @Nested
    class OnError {

        private final DockingControl underTest = aDockingControl().build();

        @Test
        void rejectsADepartureFromAShipThatIsNotDocked() {
            var swift = aShip("Swift", underTest);

            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.departed(swift))
                    .withMessage("Swift is not docked");
        }

        @Test
        void rejectsADepartureFromAShipStillInLine() {
            underTest.requestDocking(aShip("Swift", underTest));
            var oreMule = aShip("Ore Mule", underTest);
            underTest.requestDocking(oreMule);

            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.departed(oreMule))
                    .withMessage("Ore Mule is not docked");
        }

        @Test
        void rejectsASecondRequestFromADockedShip() {
            var swift = aShip("Swift", underTest);
            underTest.requestDocking(swift);

            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.requestDocking(swift))
                    .withMessage("Swift has already asked to dock");
        }

        @Test
        void rejectsASecondRequestFromAShipInLine() {
            underTest.requestDocking(aShip("Swift", underTest));
            var oreMule = aShip("Ore Mule", underTest);
            underTest.requestDocking(oreMule);

            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.requestDocking(oreMule))
                    .withMessage("Ore Mule has already asked to dock");
        }

        @Test
        void rejectsAControlWithNoPads() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aDockingControl().pads().build())
                    .withMessage("Docking control needs at least one pad");
        }

        @Test
        void rejectsAControlWithNoTugs() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aDockingControl().tugs().build())
                    .withMessage("Docking control needs at least one tug");
        }
    }
}
