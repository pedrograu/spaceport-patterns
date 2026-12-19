package spaceport.patterns.singleton;

public final class LaunchControl {

    private final MissionClock clock = MissionClock.INSTANCE;

    public void burn(long seconds) {
        clock.advance(seconds);
    }

    public MissionClock clock() {
        return clock;
    }
}
