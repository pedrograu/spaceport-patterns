package spaceport.patterns.mvc;

import java.util.List;

final class DashboardFixtures {

    private DashboardFixtures() {
    }

    static ShipStatus anyShip() {
        return aShip().build();
    }

    static ShipBuilder aShip() {
        return new ShipBuilder();
    }

    static FuelModel aModel(ShipStatus... ships) {
        return new FuelModel(List.of(ships));
    }

    static final class ShipBuilder {

        private String name = "any-ship";
        private int fuelPercent = 60;
        private int priority = 2;

        ShipBuilder name(String name) {
            this.name = name;
            return this;
        }

        ShipBuilder fuelPercent(int fuelPercent) {
            this.fuelPercent = fuelPercent;
            return this;
        }

        ShipBuilder priority(int priority) {
            this.priority = priority;
            return this;
        }

        ShipStatus build() {
            return new ShipStatus(name, fuelPercent, priority);
        }
    }
}
