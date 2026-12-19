package spaceport.patterns.flyweight;

import java.util.List;

public final class FlyweightDemo {

    public static void main(String[] args) {
        var chart = new StarChart(new MarkerTypes());
        var keys = List.of("hazard", "waypoint", "refuelling");
        for (int i = 0; i < 10_000; i++) {
            chart.place(keys.get(i % keys.size()), i * 7 % 1000, i * 13 % 1000);
        }

        var markers = chart.markers();
        System.out.println("Placed " + chart.markerCount() + " markers on the star chart");
        System.out.println("Marker type objects in memory: " + chart.typeCount());
        markers.subList(0, 3).forEach(marker -> System.out.println(marker.render()));
        var shared = markers.get(0).type() == markers.get(3).type();
        System.out.println("Markers 0 and 3 share one type object: " + (shared ? "yes" : "no"));
    }
}
