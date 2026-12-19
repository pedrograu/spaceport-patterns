package spaceport.patterns.iterator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public final class PriorityCargoBay implements Iterable<Shipment> {

    private final SortedMap<Integer, List<Shipment>> byPriority = new TreeMap<>();

    public void load(int priority, Shipment shipment) {
        byPriority.computeIfAbsent(priority, p -> new ArrayList<>()).add(shipment);
    }

    @Override
    public Iterator<Shipment> iterator() {
        return byPriority.values().stream().flatMap(List::stream).iterator();
    }
}
