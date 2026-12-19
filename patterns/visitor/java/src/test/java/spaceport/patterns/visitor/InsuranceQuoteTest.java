package spaceport.patterns.visitor;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.visitor.CargoFixtures.aBulkCargo;
import static spaceport.patterns.visitor.CargoFixtures.aHazardousCargo;
import static spaceport.patterns.visitor.CargoFixtures.aPerishableCargo;

import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class InsuranceQuoteTest {

    private final InsuranceQuote underTest = new InsuranceQuote();

    @Nested
    class ForBulkCargo {

        @Test
        void charges2CreditsPerTonne() {
            var cargo = aBulkCargo().weightTonnes(400).build();

            assertThat(cargo.accept(underTest)).isEqualTo(800);
        }
    }

    @Nested
    class ForHazardousCargo {

        @Test
        void charges10CreditsPerTonnePerHazardClass() {
            var cargo = aHazardousCargo().weightTonnes(50).hazardClass(3).build();

            assertThat(cargo.accept(underTest)).isEqualTo(1500);
        }
    }

    @Nested
    class ForPerishableCargo {

        @Test
        void charges5CreditsPerTonnePlusSpoilageCover() {
            var cargo = aPerishableCargo().weightTonnes(20).build();

            assertThat(cargo.accept(underTest)).isEqualTo(600);
        }
    }

    @Nested
    class ForAManifest {

        @Test
        void addsUpTheQuoteForEveryShipment() {
            List<Cargo> manifest = List.of(
                    aBulkCargo().weightTonnes(400).build(),
                    aHazardousCargo().weightTonnes(50).hazardClass(3).build(),
                    aPerishableCargo().weightTonnes(20).build());

            assertThat(underTest.total(manifest)).isEqualTo(2900);
        }

        @Test
        void quotesNothingForAnEmptyManifest() {
            assertThat(underTest.total(List.of())).isZero();
        }
    }
}
