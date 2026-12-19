package spaceport.patterns.mvc;

import java.util.List;

public final class ShipPanel implements Panel {

    private final String ship;

    public ShipPanel(String ship) {
        this.ship = ship;
    }

    @Override
    public List<String> render(List<ShipStatus> ships) {
        var status = ships.stream()
                .filter(candidate -> candidate.name().equals(ship))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ship: " + ship));
        return List.of("%-9s| %3d%% fuel | priority %d"
                .formatted(status.name(), status.fuelPercent(), status.priority()));
    }
}
