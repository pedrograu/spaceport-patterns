package spaceport.patterns.command;

public final class DeploySolarPanels implements Command {

    private final SolarPanels panels;
    private boolean wereDeployed;

    public DeploySolarPanels(SolarPanels panels) {
        this.panels = panels;
    }

    @Override
    public void execute() {
        wereDeployed = panels.isDeployed();
        panels.deploy();
    }

    @Override
    public void undo() {
        if (!wereDeployed) {
            panels.retract();
        }
    }

    @Override
    public String description() {
        return "Deploy solar panels";
    }
}
