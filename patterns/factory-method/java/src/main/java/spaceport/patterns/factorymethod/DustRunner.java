package spaceport.patterns.factorymethod;

public final class DustRunner implements Ship {

    @Override
    public String name() {
        return "Dust Runner";
    }

    @Override
    public String feature() {
        return "sealed against dust storms";
    }
}
