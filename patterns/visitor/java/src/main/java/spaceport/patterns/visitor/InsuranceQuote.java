package spaceport.patterns.visitor;

import java.util.List;

public final class InsuranceQuote implements CargoVisitor<Integer> {

    public int total(List<Cargo> manifest) {
        return manifest.stream().mapToInt(cargo -> cargo.accept(this)).sum();
    }

    @Override
    public Integer visit(BulkCargo cargo) {
        return cargo.weightTonnes() * 2;
    }

    @Override
    public Integer visit(HazardousCargo cargo) {
        return cargo.weightTonnes() * 10 * cargo.hazardClass();
    }

    @Override
    public Integer visit(PerishableCargo cargo) {
        return cargo.weightTonnes() * 5 + 500;
    }
}
