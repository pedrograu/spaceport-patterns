package spaceport.patterns.mvc;

import java.util.List;

public final class SummaryPanel implements Panel {

    private static final int LOW_FUEL_PERCENT = 50;

    @Override
    public List<String> render(List<ShipStatus> ships) {
        var low = ships.stream().filter(ship -> ship.fuelPercent() < LOW_FUEL_PERCENT).count();
        return List.of("Fuel dashboard | low on fuel: %d of %d".formatted(low, ships.size()));
    }
}
