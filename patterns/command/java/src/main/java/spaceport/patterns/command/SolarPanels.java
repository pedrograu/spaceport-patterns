package spaceport.patterns.command;

public final class SolarPanels {

    private boolean deployed;

    public void deploy() {
        deployed = true;
    }

    public void retract() {
        deployed = false;
    }

    public boolean isDeployed() {
        return deployed;
    }
}
