package spaceport.patterns.singleton

fun main() {
    val launch = LaunchControl()
    val docking = DockingControl()

    println("Mission clock starts at ${MissionClock.reading()}")
    launch.burn(30)
    println("Launch control: engine burn of 30 s")
    println("Docking control reads ${docking.missionTime()}")
    println("Same clock instance: ${if (launch.clock === docking.clock) "yes" else "no"}")
}
