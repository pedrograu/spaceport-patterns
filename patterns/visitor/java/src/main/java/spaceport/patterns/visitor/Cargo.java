package spaceport.patterns.visitor;

public interface Cargo {

    String name();

    int weightTonnes();

    <R> R accept(CargoVisitor<R> visitor);

    static void requirePositiveWeight(int weightTonnes) {
        if (weightTonnes <= 0) {
            throw new IllegalArgumentException("Weight must be positive: " + weightTonnes + " t");
        }
    }
}
