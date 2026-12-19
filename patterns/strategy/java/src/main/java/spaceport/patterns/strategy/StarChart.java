package spaceport.patterns.strategy;

import java.util.List;

public final class StarChart {

    private final List<Route> routes;

    public StarChart(List<Route> routes) {
        this.routes = List.copyOf(routes);
    }

    public List<Route> routesBetween(Place from, Place to) {
        return routes.stream()
                .filter(route -> route.from() == from && route.to() == to)
                .toList();
    }
}
