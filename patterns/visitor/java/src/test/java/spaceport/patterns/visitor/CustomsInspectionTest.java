package spaceport.patterns.visitor;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.visitor.CargoFixtures.aHazardousCargo;
import static spaceport.patterns.visitor.CargoFixtures.aPerishableCargo;
import static spaceport.patterns.visitor.CargoFixtures.anyBulkCargo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CustomsInspectionTest {

    private final CustomsInspection underTest = new CustomsInspection();

    @Nested
    class ForBulkCargo {

        @Test
        void clearsIt() {
            assertThat(anyBulkCargo().accept(underTest)).isEqualTo("cleared");
        }
    }

    @Nested
    class ForHazardousCargo {

        @Test
        void clearsItWithAPermitOnBoard() {
            var cargo = aHazardousCargo().permitOnBoard(true).build();

            assertThat(cargo.accept(underTest)).isEqualTo("cleared");
        }

        @Test
        void holdsItWithoutAPermit() {
            var cargo = aHazardousCargo().permitOnBoard(false).build();

            assertThat(cargo.accept(underTest)).isEqualTo("held (no hazard permit)");
        }
    }

    @Nested
    class ForPerishableCargo {

        @Test
        void clearsItWithATemperatureLog() {
            var cargo = aPerishableCargo().temperatureLogged(true).build();

            assertThat(cargo.accept(underTest)).isEqualTo("cleared");
        }

        @Test
        void holdsItWithoutATemperatureLog() {
            var cargo = aPerishableCargo().temperatureLogged(false).build();

            assertThat(cargo.accept(underTest)).isEqualTo("held (no temperature log)");
        }
    }
}
