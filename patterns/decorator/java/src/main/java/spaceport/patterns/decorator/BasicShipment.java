package spaceport.patterns.decorator;

public record BasicShipment(int weightTonnes) implements Cargo {

    private static final int PRICE_PER_TONNE = 100;

    public BasicShipment {
        if (weightTonnes <= 0) {
            throw new IllegalArgumentException("Weight must be positive: " + weightTonnes + " t");
        }
    }

    @Override
    public int price() {
        return weightTonnes * PRICE_PER_TONNE;
    }

    @Override
    public String description() {
        return "Basic shipment (" + weightTonnes + " t)";
    }
}
