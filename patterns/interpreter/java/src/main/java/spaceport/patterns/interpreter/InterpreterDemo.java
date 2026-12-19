package spaceport.patterns.interpreter;

import java.util.ArrayList;
import java.util.List;

public final class InterpreterDemo {

    public static void main(String[] args) {
        var parser = new RuleParser();
        var rules = List.of("fuel < 20 or hull > 1000", "fuel < 50 and hull > 800");
        var expressions = rules.stream().map(parser::parse).toList();
        for (var i = 0; i < rules.size(); i++) {
            System.out.println("Rule " + (i + 1) + ": " + rules.get(i));
        }

        for (var reading : List.of(
                new TelemetryReading("Swift", 82, 640),
                new TelemetryReading("Swift", 45, 900),
                new TelemetryReading("Swift", 15, 700))) {
            var fired = new ArrayList<String>();
            for (var i = 0; i < expressions.size(); i++) {
                if (expressions.get(i).interpret(reading)) {
                    fired.add("rule " + (i + 1));
                }
            }
            System.out.printf("%s, fuel %d%%, hull %d K -> %s%n", reading.ship(), reading.fuelPercent(),
                    reading.hullKelvin(), fired.isEmpty() ? "no alert" : String.join(", ", fired));
        }

        try {
            parser.parse("fuel < 20 and");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected \"fuel < 20 and\": " + e.getMessage());
        }
    }
}
