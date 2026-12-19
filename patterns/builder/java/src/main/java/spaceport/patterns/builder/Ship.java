package spaceport.patterns.builder;

public final class Ship {

    private final String name;
    private final Engine engine;
    private final int cargoTonnes;
    private final int crew;
    private final boolean lifeSupport;
    private final Comms comms;

    private Ship(Builder builder) {
        this.name = builder.name;
        this.engine = builder.engine;
        this.cargoTonnes = builder.cargoTonnes;
        this.crew = builder.crew;
        this.lifeSupport = builder.lifeSupport;
        this.comms = builder.comms;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String name() {
        return name;
    }

    public Engine engine() {
        return engine;
    }

    public int cargoTonnes() {
        return cargoTonnes;
    }

    public int crew() {
        return crew;
    }

    public boolean hasLifeSupport() {
        return lifeSupport;
    }

    public Comms comms() {
        return comms;
    }

    public static final class Builder {

        private String name;
        private Engine engine = Engine.ION;
        private int cargoTonnes;
        private int crew;
        private boolean lifeSupport;
        private Comms comms = Comms.SHORT_RANGE;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder engine(Engine engine) {
            this.engine = engine;
            return this;
        }

        public Builder cargoBay(int tonnes) {
            this.cargoTonnes = tonnes;
            return this;
        }

        public Builder crew(int crew) {
            this.crew = crew;
            return this;
        }

        public Builder lifeSupport() {
            this.lifeSupport = true;
            return this;
        }

        public Builder comms(Comms comms) {
            this.comms = comms;
            return this;
        }

        public Ship build() {
            if (name == null || name.isBlank()) {
                throw new IllegalStateException("A ship needs a name");
            }
            if (cargoTonnes < 0) {
                throw new IllegalStateException("Cargo capacity cannot be negative");
            }
            if (crew < 0) {
                throw new IllegalStateException("Crew cannot be negative");
            }
            if (crew > 0 && !lifeSupport) {
                throw new IllegalStateException("A crewed ship needs life support");
            }
            return new Ship(this);
        }
    }
}
