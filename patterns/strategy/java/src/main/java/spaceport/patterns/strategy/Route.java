package spaceport.patterns.strategy;

public record Route(String name, Place from, Place to, int travelDays, int fuelTonnes, Risk risk) {
}
