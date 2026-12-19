package spaceport.patterns.mvc;

import java.util.function.Consumer;

public final class TrainingController implements DashboardController {

    private final FuelModel model;
    private final Consumer<String> log;

    public TrainingController(FuelModel model, Consumer<String> log) {
        this.model = model;
        this.log = log;
    }

    @Override
    public void refuel(String ship) {
        var status = model.ship(ship);
        log.accept("training: would refuel %s from %d%%".formatted(ship, status.fuelPercent()));
    }

    @Override
    public void raisePriority(String ship) {
        var status = model.ship(ship);
        log.accept("training: would raise the priority of %s from %d".formatted(ship, status.priority()));
    }
}
