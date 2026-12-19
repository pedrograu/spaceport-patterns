package spaceport.patterns.mvc;

public record ShipStatus(String name, int fuelPercent, int priority) {

    public ShipStatus {
        if (fuelPercent < 0 || fuelPercent > 100) {
            throw new IllegalArgumentException("Fuel must be between 0 and 100%: " + fuelPercent + "%");
        }
        if (priority < 1) {
            throw new IllegalArgumentException("Priority must be at least 1: " + priority);
        }
    }
}
