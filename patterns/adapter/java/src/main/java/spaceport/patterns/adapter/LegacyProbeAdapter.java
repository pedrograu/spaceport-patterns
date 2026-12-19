package spaceport.patterns.adapter;

import java.util.HashMap;
import java.util.Map;

public final class LegacyProbeAdapter implements TelemetrySource {

    private static final int CELSIUS_TO_KELVIN = 273;

    private final LegacyProbe probe;

    public LegacyProbeAdapter(LegacyProbe probe) {
        this.probe = probe;
    }

    @Override
    public TelemetryReading reading() {
        var frame = probe.transmit();
        var fields = fieldsOf(frame);
        return new TelemetryReading(
                probe.name(),
                number(fields, "FUEL", frame),
                number(fields, "TEMP", frame) + CELSIUS_TO_KELVIN);
    }

    private Map<String, String> fieldsOf(String frame) {
        var fields = new HashMap<String, String>();
        for (var field : frame.split(";", -1)) {
            var parts = field.split("=", 2);
            if (parts.length != 2) {
                throw malformed("has a malformed field '" + field + "'", frame);
            }
            fields.put(parts[0], parts[1]);
        }
        return fields;
    }

    private int number(Map<String, String> fields, String key, String frame) {
        var value = fields.get(key);
        if (value == null) {
            throw malformed("has no " + key, frame);
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw malformed("has a non-numeric " + key, frame);
        }
    }

    private IllegalArgumentException malformed(String problem, String frame) {
        return new IllegalArgumentException("Frame from " + probe.name() + " " + problem + ": " + frame);
    }
}
