package spaceport.patterns.visitor;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.visitor.CargoFixtures.aBulkCargo;
import static spaceport.patterns.visitor.CargoFixtures.aHazardousCargo;
import static spaceport.patterns.visitor.CargoFixtures.aPerishableCargo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CargoTest {

    @Nested
    class OnError {

        @Test
        void rejectsBulkCargoWithAWeightThatIsNotPositive() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aBulkCargo().weightTonnes(0).build())
                    .withMessage("Weight must be positive: 0 t");
        }

        @Test
        void rejectsHazardousCargoWithAWeightThatIsNotPositive() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aHazardousCargo().weightTonnes(-5).build())
                    .withMessage("Weight must be positive: -5 t");
        }

        @Test
        void rejectsPerishableCargoWithAWeightThatIsNotPositive() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aPerishableCargo().weightTonnes(0).build())
                    .withMessage("Weight must be positive: 0 t");
        }

        @Test
        void rejectsAHazardClassBelow1() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aHazardousCargo().hazardClass(0).build())
                    .withMessage("Hazard class must be between 1 and 9: 0");
        }

        @Test
        void rejectsAHazardClassAbove9() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> aHazardousCargo().hazardClass(10).build())
                    .withMessage("Hazard class must be between 1 and 9: 10");
        }
    }
}
