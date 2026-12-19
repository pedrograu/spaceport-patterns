package spaceport.patterns.abstractfactory;

public final class EuropaModules implements ModuleSupplier {

    @Override
    public Engine engine() {
        return new ShieldedEngine();
    }

    @Override
    public LifeSupport lifeSupport() {
        return new HeatedAirRecycler();
    }

    @Override
    public Comms comms() {
        return new HardenedTransceiver();
    }
}
