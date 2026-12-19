package spaceport.patterns.composite;

import java.util.ArrayList;
import java.util.List;

public abstract class Group implements FleetPart {

    private final String name;
    private final List<FleetPart> parts;

    protected Group(String name, List<? extends FleetPart> parts) {
        this.name = name;
        this.parts = List.copyOf(parts);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public int massTonnes() {
        return parts.stream().mapToInt(FleetPart::massTonnes).sum();
    }

    @Override
    public List<String> describe() {
        var lines = new ArrayList<String>();
        lines.add(summary());
        for (var part : parts) {
            part.describe().forEach(line -> lines.add("  " + line));
        }
        return lines;
    }
}
