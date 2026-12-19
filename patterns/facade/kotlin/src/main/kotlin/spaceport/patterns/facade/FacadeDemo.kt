package spaceport.patterns.facade

fun main() {
    val launchSequence = LaunchSequence(::println)

    launchSequence.launch("Swift")

    println("Engine warning before lift-off: launch control aborts.")
    launchSequence.abort("Swift")
}
