package spaceport.patterns.adapter;

final class TelemetryFixtures {

    private TelemetryFixtures() {
    }

    static TelemetryReading anyReading() {
        return new TelemetryReading("any-ship", 50, 500);
    }

    static LegacyProbe aLegacyProbe(String frame) {
        return new LegacyProbe("any-probe", frame);
    }

    static TelemetrySource aSource(TelemetryReading reading) {
        return () -> reading;
    }
}
