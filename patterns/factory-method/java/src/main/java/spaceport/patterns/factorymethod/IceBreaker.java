package spaceport.patterns.factorymethod;

public final class IceBreaker implements Ship {

    @Override
    public String name() {
        return "Ice Breaker";
    }

    @Override
    public String feature() {
        return "hull heated against the ice";
    }
}
