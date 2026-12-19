package spaceport.patterns.visitor;

public record HazardousCargo(String name, int weightTonnes, int hazardClass, boolean permitOnBoard) implements Cargo {

    public HazardousCargo {
        Cargo.requirePositiveWeight(weightTonnes);
        if (hazardClass < 1 || hazardClass > 9) {
            throw new IllegalArgumentException("Hazard class must be between 1 and 9: " + hazardClass);
        }
    }

    @Override
    public <R> R accept(CargoVisitor<R> visitor) {
        return visitor.visit(this);
    }
}
