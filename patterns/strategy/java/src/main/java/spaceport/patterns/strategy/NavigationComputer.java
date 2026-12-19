package spaceport.patterns.strategy;

public final class NavigationComputer {

    private final StarChart chart;
    private RouteStrategy strategy;

    public NavigationComputer(StarChart chart, RouteStrategy strategy) {
        this.chart = chart;
        this.strategy = strategy;
    }

    public void switchTo(RouteStrategy strategy) {
        this.strategy = strategy;
    }

    public Route plot(Place from, Place to) {
        var candidates = chart.routesBetween(from, to);
        if (candidates.isEmpty()) {
            throw new IllegalArgumentException("No route from " + from + " to " + to);
        }
        return strategy.choose(candidates);
    }
}
