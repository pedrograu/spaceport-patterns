package spaceport.patterns.decorator;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.decorator.CargoFixtures.aBasicShipment;

import org.junit.jupiter.api.Test;

class StackedAddOnsTest {

    @Test
    void pricesEachAddOnOnTopOfEverythingItWraps() {
        var underTest = new PriorityHandling(new Insurance(new CryoStorage(aBasicShipment(12))));

        assertThat(underTest.price()).isEqualTo(2475);
    }

    @Test
    void listsTheAddOnsInTheOrderTheyWereAdded() {
        var underTest = new PriorityHandling(new Insurance(new CryoStorage(aBasicShipment(12))));

        assertThat(underTest.description()).isEqualTo("Basic shipment (12 t), cryo-storage, insurance, priority");
    }

    @Test
    void insuresOnlyWhatItWraps() {
        var underTest = new CryoStorage(new Insurance(aBasicShipment(12)));

        assertThat(underTest.price()).isEqualTo(1620);
    }
}
