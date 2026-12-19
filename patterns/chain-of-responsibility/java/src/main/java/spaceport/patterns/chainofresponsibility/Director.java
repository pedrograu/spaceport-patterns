package spaceport.patterns.chainofresponsibility;

public final class Director extends AlertHandler {

    @Override
    public Resolution handle(Alert alert) {
        return Resolution.by("Director", alert);
    }
}
