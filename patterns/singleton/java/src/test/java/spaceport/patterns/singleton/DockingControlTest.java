package spaceport.patterns.singleton;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DockingControlTest {

    private final DockingControl underTest = new DockingControl();

    @Test
    void readsTheTimeLaunchControlAdvanced() {
        var before = MissionClock.INSTANCE.elapsedSeconds();

        new LaunchControl().burn(30);

        assertThat(underTest.missionTime()).isEqualTo("T+" + (before + 30) + " s");
    }

    @Test
    void sharesItsClockWithLaunchControl() {
        assertThat(underTest.clock()).isSameAs(new LaunchControl().clock());
    }
}
