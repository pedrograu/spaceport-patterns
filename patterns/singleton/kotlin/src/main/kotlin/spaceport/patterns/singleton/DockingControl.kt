package spaceport.patterns.singleton

class DockingControl {

    val clock = MissionClock

    fun missionTime() = clock.reading()
}
