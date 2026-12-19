package spaceport.patterns.iterator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static spaceport.patterns.iterator.CargoFixtures.aShipment;
import static spaceport.patterns.iterator.CargoFixtures.anyShipment;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SlottedCargoBayTest {

    private final SlottedCargoBay underTest = new SlottedCargoBay(4);

    @Nested
    class WhenAllSlotsAreEmpty {

        @Test
        void yieldsNoShipments() {
            assertThat(underTest).isEmpty();
        }
    }

    @Nested
    class WhenSomeSlotsAreFilled {

        @Test
        void skipsTheEmptySlots() {
            underTest.load(1, aShipment().name("Water ice").build());
            underTest.load(3, aShipment().name("Mining drills").build());

            assertThat(underTest).extracting(Shipment::name).containsExactly("Water ice", "Mining drills");
        }

        @Test
        void yieldsShipmentsInSlotOrderNotLoadingOrder() {
            underTest.load(3, aShipment().name("Mining drills").build());
            underTest.load(0, aShipment().name("Water ice").build());

            assertThat(underTest).extracting(Shipment::name).containsExactly("Water ice", "Mining drills");
        }

        @Test
        void yieldsTheLastShipmentLoadedIntoASlot() {
            underTest.load(2, aShipment().name("Water ice").build());
            underTest.load(2, aShipment().name("Mining drills").build());

            assertThat(underTest).extracting(Shipment::name).containsExactly("Mining drills");
        }
    }

    @Nested
    class WhenLoadingIntoASlotItDoesNotHave {

        @Test
        void rejectsANegativeSlot() {
            assertThatThrownBy(() -> underTest.load(-1, anyShipment()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("No slot -1 in a bay of 4 slots");
        }

        @Test
        void rejectsASlotPastTheEnd() {
            assertThatThrownBy(() -> underTest.load(4, anyShipment()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("No slot 4 in a bay of 4 slots");
        }
    }

    @Nested
    class ItsIterator {

        @Test
        void doesNotMoveOnWhenAskedTwiceForANextShipment() {
            var shipment = anyShipment();
            underTest.load(2, shipment);
            var iterator = underTest.iterator();

            iterator.hasNext();
            iterator.hasNext();

            assertThat(iterator.next()).isEqualTo(shipment);
        }

        @Test
        void givesTheNextShipmentWithoutAskingFirst() {
            var shipment = anyShipment();
            underTest.load(3, shipment);

            assertThat(underTest.iterator().next()).isEqualTo(shipment);
        }
    }
}
