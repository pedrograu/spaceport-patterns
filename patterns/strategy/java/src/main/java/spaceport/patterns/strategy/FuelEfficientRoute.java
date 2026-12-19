package spaceport.patterns.strategy;

import java.util.Comparator;
import java.util.List;

public final class FuelEfficientRoute implements RouteStrategy {

    @Override
    public Route choose(List<Route> candidates) {
        return candidates.stream()
                .min(Comparator.comparingInt(Route::fuelTonnes))
                .orElseThrow();
    }
}
