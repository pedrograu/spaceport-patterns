package spaceport.patterns.facade;

public final class LaunchSequence {

    private final FuelSystem fuel;
    private final Comms comms;
    private final FlightComputer flightComputer;
    private final DockingClamps clamps;

    public LaunchSequence(FuelSystem fuel, Comms comms, FlightComputer flightComputer, DockingClamps clamps) {
        this.fuel = fuel;
        this.comms = comms;
        this.flightComputer = flightComputer;
        this.clamps = clamps;
    }

    public void launch(String ship) {
        fuel.fill(ship);
        comms.checkLink(ship);
        flightComputer.loadCourse(ship);
        clamps.release(ship);
        flightComputer.ignite(ship);
    }

    public void abort(String ship) {
        flightComputer.shutDown(ship);
        clamps.lock(ship);
        fuel.drain(ship);
    }
}
