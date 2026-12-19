package spaceport.patterns.singleton

class LaunchControl {

    val clock = MissionClock

    fun burn(seconds: Long) = clock.advance(seconds)
}
