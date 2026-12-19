package spaceport.patterns.decorator;

final class CargoFixtures {

    private CargoFixtures() {
    }

    static Cargo anyCargo() {
        return aCargo().build();
    }

    static CargoBuilder aCargo() {
        return new CargoBuilder();
    }

    static Cargo aBasicShipment(int weightTonnes) {
        return new BasicShipment(weightTonnes);
    }

    record FixedCargo(String description, int price) implements Cargo {
    }

    static final class CargoBuilder {

        private String description = "any-cargo";
        private int price = 1000;

        CargoBuilder description(String description) {
            this.description = description;
            return this;
        }

        CargoBuilder price(int price) {
            this.price = price;
            return this;
        }

        Cargo build() {
            return new FixedCargo(description, price);
        }
    }
}
