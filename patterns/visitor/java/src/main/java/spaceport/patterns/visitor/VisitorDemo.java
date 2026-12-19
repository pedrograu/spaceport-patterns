package spaceport.patterns.visitor;

import java.util.List;

public final class VisitorDemo {

    public static void main(String[] args) {
        List<Cargo> manifest = List.of(
                new BulkCargo("Iron ore", 400),
                new HazardousCargo("Rocket fuel", 50, 3, true),
                new PerishableCargo("Fresh produce", 20, false));

        var customs = new CustomsInspection();
        System.out.println("Customs inspection of the Ore Mule:");
        for (var cargo : manifest) {
            System.out.println("  " + cargo.name() + ": " + cargo.accept(customs));
        }
        System.out.println("Insurance quote: " + new InsuranceQuote().total(manifest) + " cr");
    }
}
