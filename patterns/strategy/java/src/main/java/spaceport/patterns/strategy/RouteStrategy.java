package spaceport.patterns.strategy;

import java.util.List;

@FunctionalInterface
public interface RouteStrategy {

    Route choose(List<Route> candidates);
}
