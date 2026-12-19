package spaceport.patterns.decorator;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.decorator.CargoFixtures.aCargo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class InsuranceTest {

    @Nested
    class OnWholeCredits {

        private final Cargo underTest = new Insurance(aCargo().description("Ice cores").price(1000).build());

        @Test
        void addsTenPercentOfTheWrappedPrice() {
            assertThat(underTest.price()).isEqualTo(1100);
        }

        @Test
        void appendsInsuranceToTheDescription() {
            assertThat(underTest.description()).isEqualTo("Ice cores, insurance");
        }
    }

    @Nested
    class OnFractionsOfACredit {

        @Test
        void dropsTheFraction() {
            var underTest = new Insurance(aCargo().price(1005).build());

            assertThat(underTest.price()).isEqualTo(1105);
        }
    }
}
