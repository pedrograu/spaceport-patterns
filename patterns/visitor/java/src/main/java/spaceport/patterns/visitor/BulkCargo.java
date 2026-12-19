package spaceport.patterns.visitor;

public record BulkCargo(String name, int weightTonnes) implements Cargo {

    public BulkCargo {
        Cargo.requirePositiveWeight(weightTonnes);
    }

    @Override
    public <R> R accept(CargoVisitor<R> visitor) {
        return visitor.visit(this);
    }
}
