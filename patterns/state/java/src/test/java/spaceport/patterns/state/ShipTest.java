package spaceport.patterns.state;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.catchThrowable;
import static spaceport.patterns.state.ShipFixtures.aShip;
import static spaceport.patterns.state.ShipFixtures.anyShip;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipTest {

    @Nested
    class WhenNew {

        @Test
        void isDocked() {
            var underTest = anyShip();

            assertThat(underTest.status()).isEqualTo("docked");
        }
    }

    @Nested
    class OnAnAllowedAction {

        @Test
        void movesToTheNextState() {
            var underTest = anyShip();

            underTest.launch();

            assertThat(underTest.status()).isEqualTo("launching");
        }

        @Test
        void returnsToDockAfterAFullLifecycle() {
            var underTest = anyShip();

            underTest.launch();
            underTest.reachOrbit();
            underTest.beginLanding();
            underTest.touchDown();

            assertThat(underTest.status()).isEqualTo("docked");
        }
    }

    @Nested
    class OnARejectedAction {

        @Test
        void explainsWhy() {
            var underTest = aShip("Swift");

            assertThatIllegalStateException()
                    .isThrownBy(underTest::beginLanding)
                    .withMessage("Swift cannot begin landing: it is docked");
        }

        @Test
        void staysInTheSameState() {
            var underTest = anyShip();

            catchThrowable(underTest::touchDown);

            assertThat(underTest.status()).isEqualTo("docked");
        }
    }
}
