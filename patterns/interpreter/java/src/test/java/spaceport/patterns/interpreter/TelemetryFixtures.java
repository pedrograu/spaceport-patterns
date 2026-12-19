package spaceport.patterns.interpreter;

final class TelemetryFixtures {

    static final Expression ALWAYS = reading -> true;
    static final Expression NEVER = reading -> false;

    private TelemetryFixtures() {
    }

    static TelemetryReading anyReading() {
        return aReading().build();
    }

    static ReadingBuilder aReading() {
        return new ReadingBuilder();
    }

    static final class ReadingBuilder {

        private String ship = "any-ship";
        private int fuelPercent = 50;
        private int hullKelvin = 500;

        ReadingBuilder ship(String ship) {
            this.ship = ship;
            return this;
        }

        ReadingBuilder fuelPercent(int fuelPercent) {
            this.fuelPercent = fuelPercent;
            return this;
        }

        ReadingBuilder hullKelvin(int hullKelvin) {
            this.hullKelvin = hullKelvin;
            return this;
        }

        TelemetryReading build() {
            return new TelemetryReading(ship, fuelPercent, hullKelvin);
        }
    }
}
