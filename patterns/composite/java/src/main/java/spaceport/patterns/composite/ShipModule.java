package spaceport.patterns.composite;

import java.util.List;

public record ShipModule(String name, int massTonnes) implements FleetPart {

    public ShipModule {
        if (massTonnes <= 0) {
            throw new IllegalArgumentException("Mass must be positive: " + massTonnes + " t");
        }
    }

    @Override
    public List<String> describe() {
        return List.of(summary());
    }
}
