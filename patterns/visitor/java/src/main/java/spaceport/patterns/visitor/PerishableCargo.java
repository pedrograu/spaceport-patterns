package spaceport.patterns.visitor;

public record PerishableCargo(String name, int weightTonnes, boolean temperatureLogged) implements Cargo {

    public PerishableCargo {
        Cargo.requirePositiveWeight(weightTonnes);
    }

    @Override
    public <R> R accept(CargoVisitor<R> visitor) {
        return visitor.visit(this);
    }
}
