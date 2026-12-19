package spaceport.patterns.chainofresponsibility;

public enum Severity {
    MINOR,
    MODERATE,
    SERIOUS,
    EMERGENCY;

    public boolean isAtMost(Severity limit) {
        return compareTo(limit) <= 0;
    }
}
