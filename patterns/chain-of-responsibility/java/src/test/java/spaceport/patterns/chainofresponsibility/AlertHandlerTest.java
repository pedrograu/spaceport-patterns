package spaceport.patterns.chainofresponsibility;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.chainofresponsibility.AlertFixtures.aCrewedShipChain;
import static spaceport.patterns.chainofresponsibility.AlertFixtures.aNextHandler;
import static spaceport.patterns.chainofresponsibility.AlertFixtures.aProbeChain;
import static spaceport.patterns.chainofresponsibility.AlertFixtures.anAlert;
import static spaceport.patterns.chainofresponsibility.Severity.EMERGENCY;
import static spaceport.patterns.chainofresponsibility.Severity.MINOR;
import static spaceport.patterns.chainofresponsibility.Severity.MODERATE;
import static spaceport.patterns.chainofresponsibility.Severity.SERIOUS;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AlertHandlerTest {

    @Nested
    class OnACrewedShip {

        private final AlertHandler underTest = aCrewedShipChain();

        @Test
        void letsTheOnboardComputerHandleAMinorAlert() {
            var resolution = underTest.handle(anAlert().severity(MINOR).build());

            assertThat(resolution.handledBy()).contains("Onboard computer");
        }

        @Test
        void letsTheCrewHandleAModerateAlert() {
            var resolution = underTest.handle(anAlert().severity(MODERATE).build());

            assertThat(resolution.handledBy()).contains("Crew");
        }

        @Test
        void letsMissionControlHandleASeriousAlert() {
            var resolution = underTest.handle(anAlert().severity(SERIOUS).build());

            assertThat(resolution.handledBy()).contains("Mission control");
        }

        @Test
        void letsTheDirectorHandleAnEmergency() {
            var resolution = underTest.handle(anAlert().severity(EMERGENCY).build());

            assertThat(resolution.handledBy()).contains("Director");
        }
    }

    @Nested
    class OnAProbe {

        private final AlertHandler underTest = aProbeChain();

        @Test
        void sendsAModerateAlertStraightToMissionControl() {
            var resolution = underTest.handle(anAlert().severity(MODERATE).build());

            assertThat(resolution.handledBy()).contains("Mission control");
        }

        @Test
        void stillLetsTheOnboardComputerHandleAMinorAlert() {
            var resolution = underTest.handle(anAlert().severity(MINOR).build());

            assertThat(resolution.handledBy()).contains("Onboard computer");
        }
    }

    @Nested
    class WhenAnAlertIsAboveAHandlersAuthority {

        @Test
        void theOnboardComputerPassesOnAModerateAlert() {
            var underTest = new OnboardComputer();
            underTest.then(aNextHandler());

            var resolution = underTest.handle(anAlert().severity(MODERATE).build());

            assertThat(resolution.handledBy()).contains("Next in line");
        }

        @Test
        void theCrewPassesOnASeriousAlert() {
            var underTest = new Crew();
            underTest.then(aNextHandler());

            var resolution = underTest.handle(anAlert().severity(SERIOUS).build());

            assertThat(resolution.handledBy()).contains("Next in line");
        }

        @Test
        void missionControlPassesOnAnEmergency() {
            var underTest = new MissionControl();
            underTest.then(aNextHandler());

            var resolution = underTest.handle(anAlert().severity(EMERGENCY).build());

            assertThat(resolution.handledBy()).contains("Next in line");
        }
    }

    @Nested
    class WhenNoHandlerTakesTheAlert {

        private final AlertHandler underTest = new OnboardComputer();

        @Test
        void reportsTheAlertAsUnhandled() {
            var resolution = underTest.handle(anAlert().severity(SERIOUS).build());

            assertThat(resolution.handled()).isFalse();
        }

        @Test
        void keepsTheAlertInTheResolution() {
            var alert = anAlert().ship("Swift").severity(SERIOUS).build();

            var resolution = underTest.handle(alert);

            assertThat(resolution.alert()).isEqualTo(alert);
        }
    }
}
