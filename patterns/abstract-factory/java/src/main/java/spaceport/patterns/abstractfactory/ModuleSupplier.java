package spaceport.patterns.abstractfactory;

public interface ModuleSupplier {

    Engine engine();

    LifeSupport lifeSupport();

    Comms comms();
}
