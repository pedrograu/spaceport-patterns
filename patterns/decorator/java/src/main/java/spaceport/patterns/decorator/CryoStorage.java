package spaceport.patterns.decorator;

public final class CryoStorage extends AddOn {

    private static final int FEE = 300;

    public CryoStorage(Cargo cargo) {
        super(cargo, "cryo-storage");
    }

    @Override
    public int price() {
        return cargo.price() + FEE;
    }
}
