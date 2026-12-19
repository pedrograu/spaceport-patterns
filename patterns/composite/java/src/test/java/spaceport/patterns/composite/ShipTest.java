package spaceport.patterns.composite;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.composite.FleetFixtures.aModule;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipTest {

    @Nested
    class WithModules {

        private final Ship underTest = new Ship("Swift", aModule("Engine", 60), aModule("Comms", 10));

        @Test
        void weighsAsMuchAsItsModules() {
            assertThat(underTest.massTonnes()).isEqualTo(70);
        }

        @Test
        void listsItsModulesIndentedUnderItsName() {
            assertThat(underTest.describe()).containsExactly(
                    "Swift: 70 t",
                    "  Engine: 60 t",
                    "  Comms: 10 t");
        }
    }

    @Nested
    class WhenEmpty {

        private final Ship underTest = new Ship("Swift");

        @Test
        void weighsNothing() {
            assertThat(underTest.massTonnes()).isZero();
        }

        @Test
        void describesOnlyItself() {
            assertThat(underTest.describe()).containsExactly("Swift: 0 t");
        }
    }
}
