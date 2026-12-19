package spaceport.patterns.mvc;

import java.util.List;
import java.util.function.Consumer;

public final class DashboardView implements Panel, FuelListener {

    private final FuelModel model;
    private final Consumer<String> screen;
    private final List<Panel> panels;
    private DashboardController controller;

    public DashboardView(FuelModel model, DashboardController controller, Consumer<String> screen, Panel... panels) {
        this.model = model;
        this.controller = controller;
        this.screen = screen;
        this.panels = List.of(panels);
    }

    public void useController(DashboardController controller) {
        this.controller = controller;
    }

    public void refuelPressed(String ship) {
        controller.refuel(ship);
    }

    public void raisePriorityPressed(String ship) {
        controller.raisePriority(ship);
    }

    public void draw() {
        render(model.ships()).forEach(screen);
    }

    @Override
    public void modelChanged() {
        draw();
    }

    @Override
    public List<String> render(List<ShipStatus> ships) {
        return panels.stream().flatMap(panel -> panel.render(ships).stream()).toList();
    }
}
