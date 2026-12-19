package spaceport.patterns.strategy;

import java.util.List;

final class RouteFixtures {

    private RouteFixtures() {
    }

    static Route anyRoute() {
        return aRoute().build();
    }

    static RouteBuilder aRoute() {
        return new RouteBuilder();
    }

    static StarChart aStarChart(Route... routes) {
        return new StarChart(List.of(routes));
    }

    static final class RouteBuilder {

        private String name = "any-route";
        private Place from = Place.LUNA;
        private Place to = Place.MARS;
        private int travelDays = 100;
        private int fuelTonnes = 500;
        private Risk risk = Risk.MEDIUM;

        RouteBuilder name(String name) {
            this.name = name;
            return this;
        }

        RouteBuilder from(Place from) {
            this.from = from;
            return this;
        }

        RouteBuilder to(Place to) {
            this.to = to;
            return this;
        }

        RouteBuilder travelDays(int travelDays) {
            this.travelDays = travelDays;
            return this;
        }

        RouteBuilder fuelTonnes(int fuelTonnes) {
            this.fuelTonnes = fuelTonnes;
            return this;
        }

        RouteBuilder risk(Risk risk) {
            this.risk = risk;
            return this;
        }

        Route build() {
            return new Route(name, from, to, travelDays, fuelTonnes, risk);
        }
    }
}
