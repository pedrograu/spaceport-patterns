package spaceport.patterns.proxy;

import java.util.concurrent.atomic.AtomicLong;

public final class ProxyDemo {

    public static void main(String[] args) {
        var now = new AtomicLong();
        var lantern = new RemoteProbe(new ProbeStatus("Lantern", 82, -40));
        var dashboard = new Dashboard(new CachingProbeLink(lantern, now::get, 60));

        refreshAt(0, now, dashboard);
        refreshAt(20, now, dashboard);
        refreshAt(40, now, dashboard);
        lantern.updateReadings(new ProbeStatus("Lantern", 81, -38));
        refreshAt(90, now, dashboard);

        System.out.println("Signal round trips: " + lantern.roundTrips());
    }

    private static void refreshAt(long second, AtomicLong now, Dashboard dashboard) {
        now.set(second);
        System.out.printf("%-7s %s%n", "T+" + second + " s", dashboard.refresh());
    }
}
