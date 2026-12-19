package spaceport.patterns.decorator;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.decorator.CargoFixtures.aCargo;

import org.junit.jupiter.api.Test;

class PriorityHandlingTest {

    private final Cargo underTest = new PriorityHandling(aCargo().description("Ice cores").price(1000).build());

    @Test
    void addsHalfOfTheWrappedPrice() {
        assertThat(underTest.price()).isEqualTo(1500);
    }

    @Test
    void appendsPriorityToTheDescription() {
        assertThat(underTest.description()).isEqualTo("Ice cores, priority");
    }
}
