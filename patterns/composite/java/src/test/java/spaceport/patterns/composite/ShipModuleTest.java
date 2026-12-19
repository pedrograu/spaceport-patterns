package spaceport.patterns.composite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.composite.FleetFixtures.aModule;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipModuleTest {

    @Nested
    class OnSuccess {

        @Test
        void weighsItsOwnMass() {
            var underTest = aModule("Engine", 300);

            assertThat(underTest.massTonnes()).isEqualTo(300);
        }

        @Test
        void describesItselfOnOneLine() {
            var underTest = aModule("Engine", 300);

            assertThat(underTest.describe()).containsExactly("Engine: 300 t");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAMassThatIsNotPositive() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aModule("Engine", 0))
                    .withMessage("Mass must be positive: 0 t");
        }
    }
}
