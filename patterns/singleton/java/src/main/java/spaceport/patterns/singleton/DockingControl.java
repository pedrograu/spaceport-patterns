package spaceport.patterns.singleton;

public final class DockingControl {

    private final MissionClock clock = MissionClock.INSTANCE;

    public String missionTime() {
        return clock.reading();
    }

    public MissionClock clock() {
        return clock;
    }
}
