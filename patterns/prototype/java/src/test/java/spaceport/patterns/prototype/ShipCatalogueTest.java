package spaceport.patterns.prototype;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.prototype.ShipFixtures.aShip;
import static spaceport.patterns.prototype.ShipFixtures.anyShip;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipCatalogueTest {

    private final ShipCatalogue underTest = new ShipCatalogue();

    @Nested
    class OnSuccess {

        @Test
        void createsACopyOfTheRegisteredTemplate() {
            var template = aShip("Standard courier");
            underTest.register("standard courier", template);

            var ship = underTest.create("standard courier");

            assertThat(ship).isNotSameAs(template).usingRecursiveComparison().isEqualTo(template);
        }

        @Test
        void createsANewShipOnEveryCall() {
            underTest.register("standard courier", anyShip());

            var first = underTest.create("standard courier");
            var second = underTest.create("standard courier");

            assertThat(first).isNotSameAs(second);
        }

        @Test
        void createsFromTheTemplateRegisteredUnderTheKey() {
            underTest.register("standard courier", aShip("Standard courier"));
            underTest.register("ore hauler", aShip("Ore hauler"));

            var ship = underTest.create("ore hauler");

            assertThat(ship.name()).isEqualTo("Ore hauler");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAnUnknownKey() {
            underTest.register("standard courier", anyShip());

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.create("heavy tug"))
                    .withMessage("No template named heavy tug");
        }

        @Test
        void rejectsAKeyThatIsAlreadyRegistered() {
            underTest.register("standard courier", anyShip());

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.register("standard courier", anyShip()))
                    .withMessage("A template named standard courier is already registered");
        }
    }
}
