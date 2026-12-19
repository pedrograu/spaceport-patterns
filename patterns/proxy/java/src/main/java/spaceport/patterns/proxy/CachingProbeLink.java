package spaceport.patterns.proxy;

public final class CachingProbeLink implements ProbeLink {

    private final ProbeLink probe;
    private final MissionClock clock;
    private final long windowSeconds;
    private ProbeStatus cached;
    private long fetchedAt;

    public CachingProbeLink(ProbeLink probe, MissionClock clock, long windowSeconds) {
        this.probe = probe;
        this.clock = clock;
        this.windowSeconds = windowSeconds;
    }

    @Override
    public ProbeStatus status() {
        var now = clock.elapsedSeconds();
        if (cached == null || now - fetchedAt >= windowSeconds) {
            cached = probe.status();
            fetchedAt = now;
        }
        return cached;
    }
}
