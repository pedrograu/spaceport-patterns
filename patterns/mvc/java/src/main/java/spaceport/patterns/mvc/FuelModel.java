package spaceport.patterns.mvc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FuelModel {

    private final Map<String, ShipStatus> ships = new LinkedHashMap<>();
    private final List<FuelListener> listeners = new ArrayList<>();

    public FuelModel(List<ShipStatus> ships) {
        for (var ship : ships) {
            if (this.ships.putIfAbsent(ship.name(), ship) != null) {
                throw new IllegalArgumentException("Ship tracked twice: " + ship.name());
            }
        }
    }

    public void subscribe(FuelListener listener) {
        listeners.add(listener);
    }

    public List<ShipStatus> ships() {
        return List.copyOf(ships.values());
    }

    public ShipStatus ship(String name) {
        var ship = ships.get(name);
        if (ship == null) {
            throw new IllegalArgumentException("Unknown ship: " + name);
        }
        return ship;
    }

    public void refuel(String name) {
        var ship = ship(name);
        update(new ShipStatus(name, 100, ship.priority()));
    }

    public void raisePriority(String name) {
        var ship = ship(name);
        if (ship.priority() == 1) {
            throw new IllegalArgumentException(name + " already has priority 1");
        }
        update(new ShipStatus(name, ship.fuelPercent(), ship.priority() - 1));
    }

    private void update(ShipStatus ship) {
        ships.put(ship.name(), ship);
        for (var listener : List.copyOf(listeners)) {
            listener.modelChanged();
        }
    }
}
