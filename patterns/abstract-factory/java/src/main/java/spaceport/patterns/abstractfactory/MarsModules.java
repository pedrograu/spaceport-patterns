package spaceport.patterns.abstractfactory;

public final class MarsModules implements ModuleSupplier {

    @Override
    public Engine engine() {
        return new DustFilteredEngine();
    }

    @Override
    public LifeSupport lifeSupport() {
        return new DryAirRecycler();
    }

    @Override
    public Comms comms() {
        return new StormProofRelay();
    }
}
