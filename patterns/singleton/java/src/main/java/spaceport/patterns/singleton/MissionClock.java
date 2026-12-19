package spaceport.patterns.singleton;

public enum MissionClock {
    INSTANCE;

    private long elapsedSeconds;

    public void advance(long seconds) {
        if (seconds < 0) {
            throw new IllegalArgumentException("The mission clock cannot run backwards");
        }
        elapsedSeconds += seconds;
    }

    public long elapsedSeconds() {
        return elapsedSeconds;
    }

    public String reading() {
        return "T+" + elapsedSeconds + " s";
    }
}
