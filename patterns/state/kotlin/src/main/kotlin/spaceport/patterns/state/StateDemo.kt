package spaceport.patterns.state

fun main() {
    val swift = Ship("Swift")
    println("Swift is ${swift.status}")

    swift.attempt("launch") { launch() }
    swift.attempt("reach orbit") { reachOrbit() }
    swift.attempt("touch down") { touchDown() }
    swift.attempt("begin landing") { beginLanding() }
    swift.attempt("touch down") { touchDown() }
}

private fun Ship.attempt(action: String, step: Ship.() -> Unit) {
    val outcome = try {
        step()
        status
    } catch (rejected: IllegalStateException) {
        rejected.message
    }
    println("%-13s -> %s".format(action, outcome))
}
