package spaceport.patterns.mediator

class DockingControl(pads: List<DockingPad>, tugs: List<Tug>, private val log: (String) -> Unit) {

    private val pads = pads.toList()
    private val tugs = tugs.toList()
    private val waiting = ArrayDeque<Ship>()
    private val docked = mutableMapOf<Ship, Berth>()

    init {
        require(pads.isNotEmpty()) { "Docking control needs at least one pad" }
        require(tugs.isNotEmpty()) { "Docking control needs at least one tug" }
    }

    fun requestDocking(ship: Ship) {
        check(ship !in docked && ship !in waiting) { "${ship.name} has already asked to dock" }
        log("${ship.name} asks to dock")
        waiting.addLast(ship)
        dockWaitingShips()
        if (ship in waiting) {
            log("${ship.name} waits in line, position ${waiting.size}")
        }
    }

    fun departed(ship: Ship) {
        val berth = checkNotNull(docked.remove(ship)) { "${ship.name} is not docked" }
        berth.pad.release()
        berth.tug.release()
        log("${ship.name} leaves ${berth.pad.name} with ${berth.tug.name}")
        dockWaitingShips()
    }

    private fun dockWaitingShips() {
        while (waiting.isNotEmpty()) {
            val pad = pads.firstOrNull { it.isFree } ?: return
            val tug = tugs.firstOrNull { it.isFree } ?: return
            dock(waiting.removeFirst(), pad, tug)
        }
    }

    private fun dock(ship: Ship, pad: DockingPad, tug: Tug) {
        pad.occupy()
        tug.assign()
        docked[ship] = Berth(pad, tug)
        log("${ship.name} docks at ${pad.name}, guided by ${tug.name}")
    }

    private data class Berth(val pad: DockingPad, val tug: Tug)
}
