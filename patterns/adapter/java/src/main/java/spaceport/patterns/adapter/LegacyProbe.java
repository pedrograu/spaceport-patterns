package spaceport.patterns.adapter;

public final class LegacyProbe {

    private final String name;
    private final String frame;

    public LegacyProbe(String name, String frame) {
        this.name = name;
        this.frame = frame;
    }

    public String name() {
        return name;
    }

    public String transmit() {
        return frame;
    }
}
