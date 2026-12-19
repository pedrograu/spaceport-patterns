package spaceport.patterns.decorator;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.decorator.CargoFixtures.aCargo;

import org.junit.jupiter.api.Test;

class CryoStorageTest {

    private final Cargo underTest = new CryoStorage(aCargo().description("Ice cores").price(1000).build());

    @Test
    void addsAFixedFeeOfThreeHundredCredits() {
        assertThat(underTest.price()).isEqualTo(1300);
    }

    @Test
    void appendsCryoStorageToTheDescription() {
        assertThat(underTest.description()).isEqualTo("Ice cores, cryo-storage");
    }
}
