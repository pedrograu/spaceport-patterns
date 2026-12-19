package spaceport.patterns.mvc;

import java.util.List;
import java.util.function.Consumer;

public final class MvcDemo {

    public static void main(String[] args) {
        Consumer<String> screen = System.out::println;
        var model = new FuelModel(List.of(
                new ShipStatus("Swift", 40, 1),
                new ShipStatus("Ore Mule", 35, 2)));
        var view = new DashboardView(model, new LiveController(model), screen,
                new SummaryPanel(), new ShipPanel("Swift"), new ShipPanel("Ore Mule"));

        model.subscribe(view);
        view.draw();

        screen.accept("Operator refuels Swift.");
        view.refuelPressed("Swift");

        screen.accept("Training mode: the operator refuels Ore Mule.");
        view.useController(new TrainingController(model, screen));
        view.refuelPressed("Ore Mule");
    }
}
