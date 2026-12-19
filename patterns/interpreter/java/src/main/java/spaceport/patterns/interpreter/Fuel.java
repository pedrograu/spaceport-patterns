package spaceport.patterns.interpreter;

public record Fuel() implements Value {

    @Override
    public int interpret(TelemetryReading reading) {
        return reading.fuelPercent();
    }
}
