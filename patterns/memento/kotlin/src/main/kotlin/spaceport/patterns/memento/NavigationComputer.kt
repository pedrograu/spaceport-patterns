package spaceport.patterns.memento

sealed interface CourseSnapshot

class NavigationComputer(private var position: String, heading: Int, fuel: Int) {

    private var heading = checkHeading(heading)
    private var fuel = fuel.also { require(it >= 0) { "Fuel cannot be negative, was $it t" } }

    val status get() = "%s, heading %03d, fuel %d t".format(position, heading, fuel)

    fun correctCourse(newHeading: Int, burnTonnes: Int) {
        checkHeading(newHeading)
        require(burnTonnes >= 1) { "A burn must use at least 1 t of fuel, was $burnTonnes t" }
        require(burnTonnes <= fuel) { "Not enough fuel for a $burnTonnes t burn: $fuel t left" }
        heading = newHeading
        fuel -= burnTonnes
    }

    fun save(): CourseSnapshot = Course(position, heading, fuel)

    fun restore(snapshot: CourseSnapshot) {
        val course = snapshot as Course
        position = course.position
        heading = course.heading
        fuel = course.fuel
    }

    private data class Course(val position: String, val heading: Int, val fuel: Int) : CourseSnapshot
}

private fun checkHeading(heading: Int) =
    heading.also { require(it in 0..359) { "Heading must be between 0 and 359, was $it" } }
