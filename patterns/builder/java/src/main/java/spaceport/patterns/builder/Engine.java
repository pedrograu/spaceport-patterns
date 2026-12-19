package spaceport.patterns.builder;

public enum Engine {
    CHEMICAL("chemical"),
    ION("ion");

    private final String label;

    Engine(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
