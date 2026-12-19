package spaceport.patterns.factorymethod;

import java.util.List;

public final class FactoryMethodDemo {

    public static void main(String[] args) {
        List<Shipyard> shipyards = List.of(
                new MarsShipyard(System.out::println),
                new EuropaShipyard(System.out::println));

        for (var shipyard : shipyards) {
            shipyard.deliver();
        }
    }
}
