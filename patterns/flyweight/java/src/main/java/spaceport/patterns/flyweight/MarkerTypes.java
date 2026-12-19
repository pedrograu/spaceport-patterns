package spaceport.patterns.flyweight;

import java.util.HashMap;
import java.util.Map;

public final class MarkerTypes {

    private final Map<String, MarkerType> created = new HashMap<>();

    public MarkerType get(String key) {
        return created.computeIfAbsent(key, MarkerTypes::create);
    }

    public int count() {
        return created.size();
    }

    private static MarkerType create(String key) {
        return switch (key) {
            case "hazard" -> new MarkerType("Hazard buoy", "!", "red",
                    "Debris or radiation ahead. Keep at least 50 km clear and report any change to mission control.");
            case "waypoint" -> new MarkerType("Waypoint", "*", "blue",
                    "A fixed point on a published route. Pass within 5 km and log the time of passing.");
            case "refuelling" -> new MarkerType("Refuelling station", "F", "green",
                    "Sells fuel to passing ships. Request a docking slot before approaching.");
            default -> throw new IllegalArgumentException("Unknown marker type: " + key);
        };
    }
}
