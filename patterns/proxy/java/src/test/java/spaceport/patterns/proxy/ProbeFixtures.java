package spaceport.patterns.proxy;

final class ProbeFixtures {

    private ProbeFixtures() {
    }

    static ProbeStatus anyProbeStatus() {
        return aProbeStatus().build();
    }

    static ProbeStatusBuilder aProbeStatus() {
        return new ProbeStatusBuilder();
    }

    static RemoteProbe aRemoteProbe(ProbeStatus readings) {
        return new RemoteProbe(readings);
    }

    static final class ProbeStatusBuilder {

        private String probe = "any-probe";
        private int fuelPercent = 50;
        private int hullCelsius = -20;

        ProbeStatusBuilder probe(String probe) {
            this.probe = probe;
            return this;
        }

        ProbeStatusBuilder fuelPercent(int fuelPercent) {
            this.fuelPercent = fuelPercent;
            return this;
        }

        ProbeStatusBuilder hullCelsius(int hullCelsius) {
            this.hullCelsius = hullCelsius;
            return this;
        }

        ProbeStatus build() {
            return new ProbeStatus(probe, fuelPercent, hullCelsius);
        }
    }
}
