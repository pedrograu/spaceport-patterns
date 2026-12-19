package spaceport.patterns.visitor;

final class CargoFixtures {

    private CargoFixtures() {
    }

    static BulkCargo anyBulkCargo() {
        return aBulkCargo().build();
    }

    static HazardousCargo anyHazardousCargo() {
        return aHazardousCargo().build();
    }

    static PerishableCargo anyPerishableCargo() {
        return aPerishableCargo().build();
    }

    static BulkCargoBuilder aBulkCargo() {
        return new BulkCargoBuilder();
    }

    static HazardousCargoBuilder aHazardousCargo() {
        return new HazardousCargoBuilder();
    }

    static PerishableCargoBuilder aPerishableCargo() {
        return new PerishableCargoBuilder();
    }

    static final class BulkCargoBuilder {

        private String name = "any-bulk-cargo";
        private int weightTonnes = 100;

        BulkCargoBuilder name(String name) {
            this.name = name;
            return this;
        }

        BulkCargoBuilder weightTonnes(int weightTonnes) {
            this.weightTonnes = weightTonnes;
            return this;
        }

        BulkCargo build() {
            return new BulkCargo(name, weightTonnes);
        }
    }

    static final class HazardousCargoBuilder {

        private String name = "any-hazardous-cargo";
        private int weightTonnes = 10;
        private int hazardClass = 1;
        private boolean permitOnBoard = true;

        HazardousCargoBuilder name(String name) {
            this.name = name;
            return this;
        }

        HazardousCargoBuilder weightTonnes(int weightTonnes) {
            this.weightTonnes = weightTonnes;
            return this;
        }

        HazardousCargoBuilder hazardClass(int hazardClass) {
            this.hazardClass = hazardClass;
            return this;
        }

        HazardousCargoBuilder permitOnBoard(boolean permitOnBoard) {
            this.permitOnBoard = permitOnBoard;
            return this;
        }

        HazardousCargo build() {
            return new HazardousCargo(name, weightTonnes, hazardClass, permitOnBoard);
        }
    }

    static final class PerishableCargoBuilder {

        private String name = "any-perishable-cargo";
        private int weightTonnes = 10;
        private boolean temperatureLogged = true;

        PerishableCargoBuilder name(String name) {
            this.name = name;
            return this;
        }

        PerishableCargoBuilder weightTonnes(int weightTonnes) {
            this.weightTonnes = weightTonnes;
            return this;
        }

        PerishableCargoBuilder temperatureLogged(boolean temperatureLogged) {
            this.temperatureLogged = temperatureLogged;
            return this;
        }

        PerishableCargo build() {
            return new PerishableCargo(name, weightTonnes, temperatureLogged);
        }
    }
}
