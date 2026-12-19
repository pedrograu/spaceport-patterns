package spaceport.patterns.decorator;

public final class PriorityHandling extends AddOn {

    public PriorityHandling(Cargo cargo) {
        super(cargo, "priority");
    }

    @Override
    public int price() {
        return cargo.price() + cargo.price() / 2;
    }
}
