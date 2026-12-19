package spaceport.patterns.memento;

final class NavigationFixtures {

    private NavigationFixtures() {
    }

    static NavigationComputer anyNavigationComputer() {
        return aNavigationComputer().build();
    }

    static NavigationComputerBuilder aNavigationComputer() {
        return new NavigationComputerBuilder();
    }

    static final class NavigationComputerBuilder {

        private String position = "any-position";
        private int heading = 90;
        private int fuel = 100;

        NavigationComputerBuilder position(String position) {
            this.position = position;
            return this;
        }

        NavigationComputerBuilder heading(int heading) {
            this.heading = heading;
            return this;
        }

        NavigationComputerBuilder fuel(int fuel) {
            this.fuel = fuel;
            return this;
        }

        NavigationComputer build() {
            return new NavigationComputer(position, heading, fuel);
        }
    }
}
