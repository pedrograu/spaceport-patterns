package spaceport.patterns.proxy;

@FunctionalInterface
public interface MissionClock {

    long elapsedSeconds();
}
