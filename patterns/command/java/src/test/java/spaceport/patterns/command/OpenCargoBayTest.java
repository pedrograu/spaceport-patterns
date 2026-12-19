package spaceport.patterns.command;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class OpenCargoBayTest {

    private final CargoBay bay = new CargoBay();
    private final OpenCargoBay underTest = new OpenCargoBay(bay);

    @Nested
    class WhenExecuted {

        @Test
        void opensTheBay() {
            underTest.execute();

            assertThat(bay.isOpen()).isTrue();
        }
    }

    @Nested
    class WhenUndone {

        @Test
        void closesABayItOpened() {
            underTest.execute();

            underTest.undo();

            assertThat(bay.isOpen()).isFalse();
        }

        @Test
        void leavesOpenABayThatWasAlreadyOpen() {
            bay.open();
            underTest.execute();

            underTest.undo();

            assertThat(bay.isOpen()).isTrue();
        }
    }

    @Test
    void describesItself() {
        assertThat(underTest.description()).isEqualTo("Open cargo bay");
    }
}
