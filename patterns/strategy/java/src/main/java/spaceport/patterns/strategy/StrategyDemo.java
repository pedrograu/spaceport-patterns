package spaceport.patterns.strategy;

import static spaceport.patterns.strategy.Place.LUNA;
import static spaceport.patterns.strategy.Place.MARS;

import java.util.List;

public final class StrategyDemo {

    public static void main(String[] args) {
        var chart = new StarChart(List.of(
                new Route("Direct burn", LUNA, MARS, 70, 900, Risk.MEDIUM),
                new Route("Venus flyby", LUNA, MARS, 180, 250, Risk.HIGH),
                new Route("Hohmann transfer", LUNA, MARS, 260, 400, Risk.LOW)));

        var courier = new NavigationComputer(chart, new FastestRoute());
        var hauler = new NavigationComputer(chart, new FuelEfficientRoute());

        print("Courier", courier.plot(LUNA, MARS));
        print("Hauler", hauler.plot(LUNA, MARS));

        System.out.println("Solar storm warning: the hauler switches to the safest route.");
        hauler.switchTo(new SafestRoute());
        print("Hauler", hauler.plot(LUNA, MARS));
    }

    private static void print(String ship, Route route) {
        System.out.printf("%-8s -> %s (%d days, %d t of fuel, %s risk)%n",
                ship, route.name(), route.travelDays(), route.fuelTonnes(), route.risk());
    }
}
