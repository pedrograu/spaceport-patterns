package spaceport.patterns.mvc;

public final class LiveController implements DashboardController {

    private final FuelModel model;

    public LiveController(FuelModel model) {
        this.model = model;
    }

    @Override
    public void refuel(String ship) {
        model.refuel(ship);
    }

    @Override
    public void raisePriority(String ship) {
        model.raisePriority(ship);
    }
}
