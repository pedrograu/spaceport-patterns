package spaceport.patterns.prototype;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.prototype.ShipFixtures.anyShip;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipTest {

    @Nested
    class WhenCopied {

        @Test
        void copiesTheNameCrewAndModules() {
            var underTest = new Ship("Standard courier", 2, List.of("chemical engine", "life support"));

            var copy = underTest.copy();

            assertThat(copy).usingRecursiveComparison().isEqualTo(underTest);
        }

        @Test
        void returnsANewShip() {
            var underTest = anyShip();

            var copy = underTest.copy();

            assertThat(copy).isNotSameAs(underTest);
        }
    }

    @Nested
    class WhenACopyChanges {

        @Test
        void leavesThePrototypeModulesUnchanged() {
            var underTest = new Ship("Standard courier", 2, List.of("chemical engine"));

            underTest.copy().addModule("deep-space comms");

            assertThat(underTest.modules()).containsExactly("chemical engine");
        }

        @Test
        void leavesThePrototypeNameUnchanged() {
            var underTest = new Ship("Standard courier", 2, List.of("chemical engine"));

            underTest.copy().rename("Swift");

            assertThat(underTest.name()).isEqualTo("Standard courier");
        }
    }

    @Nested
    class WhenThePrototypeChanges {

        @Test
        void leavesEarlierCopiesUnchanged() {
            var underTest = new Ship("Standard courier", 2, List.of("chemical engine"));
            var copy = underTest.copy();

            underTest.addModule("deep-space comms");

            assertThat(copy.modules()).containsExactly("chemical engine");
        }

        @Test
        void ignoresChangesToTheListItWasBuiltFrom() {
            var modules = new ArrayList<>(List.of("chemical engine"));
            var underTest = new Ship("Standard courier", 2, modules);

            modules.add("deep-space comms");

            assertThat(underTest.modules()).containsExactly("chemical engine");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsABlankName() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new Ship("  ", 2, List.of()))
                    .withMessage("A ship needs a name");
        }

        @Test
        void rejectsRenamingToABlankName() {
            var underTest = anyShip();

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> underTest.rename(""))
                    .withMessage("A ship needs a name");
        }
    }
}
