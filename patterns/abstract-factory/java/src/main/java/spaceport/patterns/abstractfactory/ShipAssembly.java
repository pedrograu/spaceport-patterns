package spaceport.patterns.abstractfactory;

public final class ShipAssembly {

    private final ModuleSupplier supplier;

    public ShipAssembly(ModuleSupplier supplier) {
        this.supplier = supplier;
    }

    public Hauler buildHauler() {
        return new Hauler(supplier.engine(), supplier.lifeSupport(), supplier.comms());
    }
}
