package spaceport.patterns.state;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static spaceport.patterns.state.ShipFixtures.aShip;
import static spaceport.patterns.state.ShipFixtures.anyShip;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipStatesTest {

    @Nested
    class WhenDocked {

        private final ShipState underTest = new Docked();

        @Test
        void launchingStartsTheLaunch() {
            assertThat(underTest.launch(anyShip())).isInstanceOf(Launching.class);
        }

        @Test
        void cannotReachOrbit() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.reachOrbit(aShip("Swift")))
                    .withMessage("Swift cannot reach orbit: it is docked");
        }

        @Test
        void cannotBeginLanding() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.beginLanding(aShip("Swift")))
                    .withMessage("Swift cannot begin landing: it is docked");
        }

        @Test
        void cannotTouchDown() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.touchDown(aShip("Swift")))
                    .withMessage("Swift cannot touch down: it is docked");
        }
    }

    @Nested
    class WhenLaunching {

        private final ShipState underTest = new Launching();

        @Test
        void reachingOrbitPutsTheShipInOrbit() {
            assertThat(underTest.reachOrbit(anyShip())).isInstanceOf(InOrbit.class);
        }

        @Test
        void cannotLaunch() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.launch(aShip("Swift")))
                    .withMessage("Swift cannot launch: it is launching");
        }

        @Test
        void cannotBeginLanding() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.beginLanding(aShip("Swift")))
                    .withMessage("Swift cannot begin landing: it is launching");
        }

        @Test
        void cannotTouchDown() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.touchDown(aShip("Swift")))
                    .withMessage("Swift cannot touch down: it is launching");
        }
    }

    @Nested
    class WhenInOrbit {

        private final ShipState underTest = new InOrbit();

        @Test
        void beginningTheLandingStartsTheLanding() {
            assertThat(underTest.beginLanding(anyShip())).isInstanceOf(Landing.class);
        }

        @Test
        void cannotLaunch() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.launch(aShip("Swift")))
                    .withMessage("Swift cannot launch: it is in orbit");
        }

        @Test
        void cannotReachOrbit() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.reachOrbit(aShip("Swift")))
                    .withMessage("Swift cannot reach orbit: it is in orbit");
        }

        @Test
        void cannotTouchDown() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.touchDown(aShip("Swift")))
                    .withMessage("Swift cannot touch down: it is in orbit");
        }
    }

    @Nested
    class WhenLanding {

        private final ShipState underTest = new Landing();

        @Test
        void touchingDownDocksTheShip() {
            assertThat(underTest.touchDown(anyShip())).isInstanceOf(Docked.class);
        }

        @Test
        void cannotLaunch() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.launch(aShip("Swift")))
                    .withMessage("Swift cannot launch: it is landing");
        }

        @Test
        void cannotReachOrbit() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.reachOrbit(aShip("Swift")))
                    .withMessage("Swift cannot reach orbit: it is landing");
        }

        @Test
        void cannotBeginLanding() {
            assertThatIllegalStateException()
                    .isThrownBy(() -> underTest.beginLanding(aShip("Swift")))
                    .withMessage("Swift cannot begin landing: it is landing");
        }
    }
}
