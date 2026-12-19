package spaceport.patterns.visitor;

public interface CargoVisitor<R> {

    R visit(BulkCargo cargo);

    R visit(HazardousCargo cargo);

    R visit(PerishableCargo cargo);
}
