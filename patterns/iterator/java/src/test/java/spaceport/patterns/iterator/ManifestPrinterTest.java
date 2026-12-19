package spaceport.patterns.iterator;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.iterator.CargoFixtures.aShipment;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ManifestPrinterTest {

    private final List<String> screen = new ArrayList<>();
    private final ManifestPrinter underTest = new ManifestPrinter(screen::add);

    @Nested
    class WithCargo {

        @Test
        void printsTheHeaderAndOneLinePerShipment() {
            underTest.print("Hauler", List.of(
                    aShipment().name("Water ice").weightTonnes(55).destination(Place.EARTH).build(),
                    aShipment().name("Mining drills").weightTonnes(30).destination(Place.MARS).build()));

            assertThat(screen).containsExactly(
                    "Hauler manifest:",
                    "  Water ice         55 t -> EARTH",
                    "  Mining drills     30 t -> MARS");
        }
    }

    @Nested
    class WithoutCargo {

        @Test
        void saysTheBayIsEmpty() {
            underTest.print("Courier Swift", List.of());

            assertThat(screen).containsExactly("Courier Swift manifest:", "  (empty)");
        }
    }
}
