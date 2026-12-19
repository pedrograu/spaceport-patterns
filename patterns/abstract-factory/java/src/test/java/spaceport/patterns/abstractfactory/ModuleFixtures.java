package spaceport.patterns.abstractfactory;

import java.util.List;

final class ModuleFixtures {

    private ModuleFixtures() {
    }

    static Engine anyEngine() {
        return new FakeEngine(Site.MARS, "any-engine");
    }

    static LifeSupport anyLifeSupport() {
        return new FakeLifeSupport(Site.MARS, "any-life-support");
    }

    static Comms anyComms() {
        return new FakeComms(Site.MARS, "any-comms");
    }

    static ModuleSupplier aSupplier(Engine engine, LifeSupport lifeSupport, Comms comms) {
        return new ModuleSupplier() {

            @Override
            public Engine engine() {
                return engine;
            }

            @Override
            public LifeSupport lifeSupport() {
                return lifeSupport;
            }

            @Override
            public Comms comms() {
                return comms;
            }
        };
    }

    static List<Site> sitesOf(Hauler hauler) {
        return List.of(hauler.engine().site(), hauler.lifeSupport().site(), hauler.comms().site());
    }

    private record FakeEngine(Site site, String description) implements Engine {
    }

    private record FakeLifeSupport(Site site, String description) implements LifeSupport {
    }

    private record FakeComms(Site site, String description) implements Comms {
    }
}
