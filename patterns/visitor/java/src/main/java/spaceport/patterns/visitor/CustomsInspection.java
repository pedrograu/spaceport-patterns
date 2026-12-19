package spaceport.patterns.visitor;

public final class CustomsInspection implements CargoVisitor<String> {

    @Override
    public String visit(BulkCargo cargo) {
        return "cleared";
    }

    @Override
    public String visit(HazardousCargo cargo) {
        return cargo.permitOnBoard() ? "cleared" : "held (no hazard permit)";
    }

    @Override
    public String visit(PerishableCargo cargo) {
        return cargo.temperatureLogged() ? "cleared" : "held (no temperature log)";
    }
}
