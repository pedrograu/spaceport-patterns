package spaceport.patterns.facade

fun anyShip() = "any-ship"

fun aLaunchSequence(screen: (String) -> Unit) = LaunchSequence(screen)
