package spaceport.patterns.command;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DeploySolarPanelsTest {

    private final SolarPanels panels = new SolarPanels();
    private final DeploySolarPanels underTest = new DeploySolarPanels(panels);

    @Nested
    class WhenExecuted {

        @Test
        void deploysThePanels() {
            underTest.execute();

            assertThat(panels.isDeployed()).isTrue();
        }
    }

    @Nested
    class WhenUndone {

        @Test
        void retractsPanelsItDeployed() {
            underTest.execute();

            underTest.undo();

            assertThat(panels.isDeployed()).isFalse();
        }

        @Test
        void leavesDeployedPanelsThatWereAlreadyDeployed() {
            panels.deploy();
            underTest.execute();

            underTest.undo();

            assertThat(panels.isDeployed()).isTrue();
        }
    }

    @Test
    void describesItself() {
        assertThat(underTest.description()).isEqualTo("Deploy solar panels");
    }
}
