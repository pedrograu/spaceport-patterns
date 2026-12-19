package spaceport.patterns.adapter;

import java.util.List;

public final class AdapterDemo {

    public static void main(String[] args) {
        var swift = new ShipComputer("Swift", 82, 640);
        var lantern = new LegacyProbe("Lantern", "FUEL=40;TEMP=-63");

        System.out.println("Lantern transmits: " + lantern.transmit());

        var dashboard = new Dashboard(
                List.of(swift, new LegacyProbeAdapter(lantern)),
                System.out::println);

        System.out.println("Mission control dashboard:");
        dashboard.refresh();
    }
}
