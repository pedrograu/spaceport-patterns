package spaceport.patterns.facade

class FuelSystem(private val screen: (String) -> Unit) {

    fun fill(ship: String) = screen("Fuel system     | $ship: tanks filled")

    fun drain(ship: String) = screen("Fuel system     | $ship: tanks drained")
}

class Comms(private val screen: (String) -> Unit) {

    fun checkLink(ship: String) = screen("Comms           | $ship: link to launch control checked")
}

class FlightComputer(private val screen: (String) -> Unit) {

    fun loadCourse(ship: String) = screen("Flight computer | $ship: course loaded")

    fun ignite(ship: String) = screen("Flight computer | $ship: engines ignited")

    fun shutDown(ship: String) = screen("Flight computer | $ship: engines shut down")
}

class DockingClamps(private val screen: (String) -> Unit) {

    fun release(ship: String) = screen("Docking clamps  | $ship: released")

    fun lock(ship: String) = screen("Docking clamps  | $ship: locked")
}
