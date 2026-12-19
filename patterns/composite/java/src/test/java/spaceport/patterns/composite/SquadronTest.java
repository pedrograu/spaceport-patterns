package spaceport.patterns.composite;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.composite.FleetFixtures.aModule;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SquadronTest {

    @Nested
    class WithShips {

        private final Squadron underTest = new Squadron("Lunar Freight",
                new Ship("Dust Runner", aModule("Cargo bay", 850)),
                new Ship("Swift", aModule("Engine", 60)));

        @Test
        void weighsAsMuchAsItsShips() {
            assertThat(underTest.massTonnes()).isEqualTo(910);
        }

        @Test
        void listsEachShipWithItsModules() {
            assertThat(underTest.describe()).containsExactly(
                    "Lunar Freight: 910 t",
                    "  Dust Runner: 850 t",
                    "    Cargo bay: 850 t",
                    "  Swift: 60 t",
                    "    Engine: 60 t");
        }
    }

    @Nested
    class WhenNested {

        private final Squadron underTest = new Squadron("Orbital Freight",
                new Squadron("Lunar Freight", new Ship("Swift", aModule("Engine", 60))),
                new Ship("Dust Runner", aModule("Cargo bay", 850)));

        @Test
        void includesTheMassOfTheSquadronsInside() {
            assertThat(underTest.massTonnes()).isEqualTo(910);
        }

        @Test
        void indentsEachLevelOneStepFurther() {
            assertThat(underTest.describe()).containsExactly(
                    "Orbital Freight: 910 t",
                    "  Lunar Freight: 60 t",
                    "    Swift: 60 t",
                    "      Engine: 60 t",
                    "  Dust Runner: 850 t",
                    "    Cargo bay: 850 t");
        }
    }

    @Nested
    class WhenEmpty {

        private final Squadron underTest = new Squadron("Lunar Freight");

        @Test
        void weighsNothing() {
            assertThat(underTest.massTonnes()).isZero();
        }

        @Test
        void describesOnlyItself() {
            assertThat(underTest.describe()).containsExactly("Lunar Freight: 0 t");
        }
    }
}
