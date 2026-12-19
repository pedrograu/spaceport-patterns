package spaceport.patterns.singleton

object MissionClock {

    var elapsedSeconds: Long = 0
        private set

    fun advance(seconds: Long) {
        require(seconds >= 0) { "The mission clock cannot run backwards" }
        elapsedSeconds += seconds
    }

    fun reading() = "T+$elapsedSeconds s"
}
