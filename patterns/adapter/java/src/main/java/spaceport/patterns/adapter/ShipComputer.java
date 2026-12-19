package spaceport.patterns.adapter;

public final class ShipComputer implements TelemetrySource {

    private final String ship;
    private final int fuelPercent;
    private final int hullKelvin;

    public ShipComputer(String ship, int fuelPercent, int hullKelvin) {
        this.ship = ship;
        this.fuelPercent = fuelPercent;
        this.hullKelvin = hullKelvin;
    }

    @Override
    public TelemetryReading reading() {
        return new TelemetryReading(ship, fuelPercent, hullKelvin);
    }
}
