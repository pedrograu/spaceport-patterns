package spaceport.patterns.proxy;

public final class Dashboard {

    private final ProbeLink link;

    public Dashboard(ProbeLink link) {
        this.link = link;
    }

    public String refresh() {
        var status = link.status();
        return status.probe() + ": fuel " + status.fuelPercent() + "%, hull " + status.hullCelsius() + " C";
    }
}
