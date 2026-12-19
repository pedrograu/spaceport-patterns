package spaceport.patterns.state;

public final class StateDemo {

    public static void main(String[] args) {
        var swift = new Ship("Swift");
        System.out.println("Swift is " + swift.status());

        attempt(swift, "launch", swift::launch);
        attempt(swift, "reach orbit", swift::reachOrbit);
        attempt(swift, "touch down", swift::touchDown);
        attempt(swift, "begin landing", swift::beginLanding);
        attempt(swift, "touch down", swift::touchDown);
    }

    private static void attempt(Ship ship, String action, Runnable step) {
        try {
            step.run();
            System.out.printf("%-13s -> %s%n", action, ship.status());
        } catch (IllegalStateException rejected) {
            System.out.printf("%-13s -> %s%n", action, rejected.getMessage());
        }
    }
}
