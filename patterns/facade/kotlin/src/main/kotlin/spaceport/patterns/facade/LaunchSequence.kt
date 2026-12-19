package spaceport.patterns.facade

class LaunchSequence(
    private val fuel: FuelSystem,
    private val comms: Comms,
    private val flightComputer: FlightComputer,
    private val clamps: DockingClamps,
) {

    constructor(screen: (String) -> Unit) :
        this(FuelSystem(screen), Comms(screen), FlightComputer(screen), DockingClamps(screen))

    fun launch(ship: String) {
        fuel.fill(ship)
        comms.checkLink(ship)
        flightComputer.loadCourse(ship)
        clamps.release(ship)
        flightComputer.ignite(ship)
    }

    fun abort(ship: String) {
        flightComputer.shutDown(ship)
        clamps.lock(ship)
        fuel.drain(ship)
    }
}
