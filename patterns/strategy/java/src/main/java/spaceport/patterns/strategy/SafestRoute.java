package spaceport.patterns.strategy;

import java.util.Comparator;
import java.util.List;

public final class SafestRoute implements RouteStrategy {

    @Override
    public Route choose(List<Route> candidates) {
        return candidates.stream()
                .min(Comparator.comparing(Route::risk).thenComparingInt(Route::travelDays))
                .orElseThrow();
    }
}
