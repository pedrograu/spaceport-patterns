package spaceport.patterns.builder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static spaceport.patterns.builder.ShipFixtures.aShip;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipBuilderTest {

    @Nested
    class OnSuccess {

        @Test
        void fillsInDefaultsForThePartsNotSpecified() {
            var underTest = Ship.builder().name("Lookout");

            var ship = underTest.build();

            assertThat(ship.engine()).isEqualTo(Engine.ION);
            assertThat(ship.cargoTonnes()).isZero();
            assertThat(ship.crew()).isZero();
            assertThat(ship.hasLifeSupport()).isFalse();
            assertThat(ship.comms()).isEqualTo(Comms.SHORT_RANGE);
        }

        @Test
        void keepsEveryPartSpecified() {
            var underTest = Ship.builder()
                    .name("Swift")
                    .engine(Engine.CHEMICAL)
                    .cargoBay(20)
                    .crew(2)
                    .lifeSupport()
                    .comms(Comms.DEEP_SPACE);

            var ship = underTest.build();

            assertThat(ship.name()).isEqualTo("Swift");
            assertThat(ship.engine()).isEqualTo(Engine.CHEMICAL);
            assertThat(ship.cargoTonnes()).isEqualTo(20);
            assertThat(ship.crew()).isEqualTo(2);
            assertThat(ship.hasLifeSupport()).isTrue();
            assertThat(ship.comms()).isEqualTo(Comms.DEEP_SPACE);
        }

        @Test
        void acceptsTheStepsInAnyOrder() {
            var underTest = Ship.builder().lifeSupport().crew(2).cargoBay(20).name("Swift");

            var ship = underTest.build();

            assertThat(ship)
                    .usingRecursiveComparison()
                    .isEqualTo(Ship.builder().name("Swift").cargoBay(20).crew(2).lifeSupport().build());
        }

        @Test
        void leavesABuiltShipUnchangedWhenTheBuilderGoesOn() {
            var underTest = aShip().cargoBay(20);
            var ship = underTest.build();

            underTest.cargoBay(300);

            assertThat(ship.cargoTonnes()).isEqualTo(20);
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAShipWithoutAName() {
            var underTest = Ship.builder();

            assertThatIllegalStateException()
                    .isThrownBy(underTest::build)
                    .withMessage("A ship needs a name");
        }

        @Test
        void rejectsABlankName() {
            var underTest = aShip().name("  ");

            assertThatIllegalStateException()
                    .isThrownBy(underTest::build)
                    .withMessage("A ship needs a name");
        }

        @Test
        void rejectsANegativeCargoCapacity() {
            var underTest = aShip().cargoBay(-1);

            assertThatIllegalStateException()
                    .isThrownBy(underTest::build)
                    .withMessage("Cargo capacity cannot be negative");
        }

        @Test
        void rejectsANegativeCrew() {
            var underTest = aShip().crew(-1);

            assertThatIllegalStateException()
                    .isThrownBy(underTest::build)
                    .withMessage("Crew cannot be negative");
        }

        @Test
        void rejectsACrewedShipWithoutLifeSupport() {
            var underTest = aShip().crew(4);

            assertThatIllegalStateException()
                    .isThrownBy(underTest::build)
                    .withMessage("A crewed ship needs life support");
        }
    }
}
