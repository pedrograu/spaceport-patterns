package spaceport.patterns.flyweight;

final class MarkerFixtures {

    private MarkerFixtures() {
    }

    static MarkerType anyMarkerType() {
        return new MarkerType("Hazard buoy", "!", "red", "any-description");
    }

    static StarChart aStarChart() {
        return new StarChart(new MarkerTypes());
    }
}
