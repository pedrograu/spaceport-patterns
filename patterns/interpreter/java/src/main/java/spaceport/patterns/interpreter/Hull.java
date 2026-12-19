package spaceport.patterns.interpreter;

public record Hull() implements Value {

    @Override
    public int interpret(TelemetryReading reading) {
        return reading.hullKelvin();
    }
}
