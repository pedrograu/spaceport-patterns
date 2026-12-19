package spaceport.patterns.prototype;

import java.util.HashMap;
import java.util.Map;

public final class ShipCatalogue {

    private final Map<String, Ship> templates = new HashMap<>();

    public void register(String key, Ship prototype) {
        if (templates.putIfAbsent(key, prototype) != null) {
            throw new IllegalArgumentException("A template named " + key + " is already registered");
        }
    }

    public Ship create(String key) {
        var prototype = templates.get(key);
        if (prototype == null) {
            throw new IllegalArgumentException("No template named " + key);
        }
        return prototype.copy();
    }
}
