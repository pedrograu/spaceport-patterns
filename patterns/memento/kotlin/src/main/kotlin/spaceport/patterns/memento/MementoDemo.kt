package spaceport.patterns.memento

fun main() {
    val swift = NavigationComputer("Luna-Mars transfer", heading = 90, fuel = 120)
    val recorder = FlightRecorder(swift, ::println)

    report(swift)
    recorder.save()

    println("Crew:     correction to heading 135, burning 50 t")
    swift.correctCourse(newHeading = 135, burnTonnes = 50)
    report(swift)

    recorder.restoreLast()
    report(swift)
}

private fun report(swift: NavigationComputer) {
    println("Swift:    ${swift.status}")
}
