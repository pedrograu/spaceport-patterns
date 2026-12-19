package spaceport.patterns.command

fun main() {
    val panels = SolarPanels()
    val bay = CargoBay()
    val thrusters = Thrusters()
    val console = MissionConsole(::println)

    console.run(DeploySolarPanels(panels))
    console.run(FireThrusters(thrusters, seconds = 10))
    console.run(MacroCommand("Prepare for docking", OpenCargoBay(bay), FireThrusters(thrusters, seconds = 5)))
    report(panels, bay, thrusters)

    console.undoLast()
    report(panels, bay, thrusters)

    console.undoLast()
    report(panels, bay, thrusters)
}

private fun report(panels: SolarPanels, bay: CargoBay, thrusters: Thrusters) {
    val panelState = if (panels.isDeployed) "deployed" else "retracted"
    val bayState = if (bay.isOpen) "open" else "closed"
    println("Ship: panels $panelState, cargo bay $bayState, speed ${thrusters.speed} m/s")
}
