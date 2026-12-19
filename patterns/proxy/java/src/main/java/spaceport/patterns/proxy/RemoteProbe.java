package spaceport.patterns.proxy;

public final class RemoteProbe implements ProbeLink {

    private ProbeStatus readings;
    private int roundTrips;

    public RemoteProbe(ProbeStatus readings) {
        this.readings = readings;
    }

    public void updateReadings(ProbeStatus readings) {
        this.readings = readings;
    }

    @Override
    public ProbeStatus status() {
        roundTrips++;
        return readings;
    }

    public int roundTrips() {
        return roundTrips;
    }
}
