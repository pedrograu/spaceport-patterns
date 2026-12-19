package spaceport.patterns.memento

class FlightRecorder(private val computer: NavigationComputer, private val log: (String) -> Unit) {

    private val snapshots = ArrayDeque<CourseSnapshot>()

    fun save() {
        snapshots.addLast(computer.save())
        log("Recorder: course saved")
    }

    fun restoreLast() {
        val snapshot = snapshots.removeLastOrNull() ?: error("No saved course to restore")
        computer.restore(snapshot)
        log("Recorder: course restored")
    }
}
