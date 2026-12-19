package spaceport.patterns.iterator;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.iterator.CargoFixtures.aShipment;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PriorityCargoBayTest {

    private final PriorityCargoBay underTest = new PriorityCargoBay();

    @Nested
    class WhenEmpty {

        @Test
        void yieldsNoShipments() {
            assertThat(underTest).isEmpty();
        }
    }

    @Nested
    class WhenLoaded {

        @Test
        void yieldsTheMostUrgentShipmentsFirst() {
            underTest.load(3, aShipment().name("Spare parts").build());
            underTest.load(1, aShipment().name("Medical supplies").build());
            underTest.load(2, aShipment().name("Survey drones").build());

            assertThat(underTest).extracting(Shipment::name)
                    .containsExactly("Medical supplies", "Survey drones", "Spare parts");
        }

        @Test
        void keepsTheLoadingOrderWithinAPriority() {
            underTest.load(1, aShipment().name("Medical supplies").build());
            underTest.load(1, aShipment().name("Lab samples").build());

            assertThat(underTest).extracting(Shipment::name).containsExactly("Medical supplies", "Lab samples");
        }
    }
}
