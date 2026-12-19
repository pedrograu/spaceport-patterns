package spaceport.patterns.flyweight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StarChart {

    private final MarkerTypes types;
    private final List<Marker> markers = new ArrayList<>();

    public StarChart(MarkerTypes types) {
        this.types = types;
    }

    public Marker place(String typeKey, int x, int y) {
        var marker = new Marker(types.get(typeKey), x, y);
        markers.add(marker);
        return marker;
    }

    public List<Marker> markers() {
        return Collections.unmodifiableList(markers);
    }

    public int markerCount() {
        return markers.size();
    }

    public int typeCount() {
        return types.count();
    }
}
