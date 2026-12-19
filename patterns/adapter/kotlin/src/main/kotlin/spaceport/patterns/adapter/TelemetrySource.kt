package spaceport.patterns.adapter

fun interface TelemetrySource {
    fun reading(): TelemetryReading
}
