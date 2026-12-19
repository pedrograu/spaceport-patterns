package spaceport.patterns.decorator;

public abstract class AddOn implements Cargo {

    protected final Cargo cargo;
    private final String name;

    protected AddOn(Cargo cargo, String name) {
        this.cargo = cargo;
        this.name = name;
    }

    @Override
    public String description() {
        return cargo.description() + ", " + name;
    }
}
