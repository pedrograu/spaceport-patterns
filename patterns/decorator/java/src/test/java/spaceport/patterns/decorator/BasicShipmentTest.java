package spaceport.patterns.decorator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BasicShipmentTest {

    @Nested
    class OnSuccess {

        private final Cargo underTest = new BasicShipment(12);

        @Test
        void chargesOneHundredCreditsPerTonne() {
            assertThat(underTest.price()).isEqualTo(1200);
        }

        @Test
        void describesItselfWithItsWeight() {
            assertThat(underTest.description()).isEqualTo("Basic shipment (12 t)");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAWeightThatIsNotPositive() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new BasicShipment(0))
                    .withMessage("Weight must be positive: 0 t");
        }
    }
}
