package spaceport.patterns.singleton;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LaunchControlTest {

    private final LaunchControl underTest = new LaunchControl();

    @Test
    void advancesTheMissionClockByTheBurn() {
        var before = MissionClock.INSTANCE.elapsedSeconds();

        underTest.burn(30);

        assertThat(MissionClock.INSTANCE.elapsedSeconds()).isEqualTo(before + 30);
    }
}
