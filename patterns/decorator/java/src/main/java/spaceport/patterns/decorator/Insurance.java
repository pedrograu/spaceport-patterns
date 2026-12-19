package spaceport.patterns.decorator;

public final class Insurance extends AddOn {

    public Insurance(Cargo cargo) {
        super(cargo, "insurance");
    }

    @Override
    public int price() {
        return cargo.price() + cargo.price() / 10;
    }
}
