package spaceport.patterns.builder;

public enum Comms {
    SHORT_RANGE("short-range"),
    DEEP_SPACE("deep-space");

    private final String label;

    Comms(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
