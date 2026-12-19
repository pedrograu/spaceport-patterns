package spaceport.patterns.observer

class TelemetryFeed {

    private val listeners = mutableListOf<TelemetryListener>()

    fun subscribe(listener: TelemetryListener) {
        listeners += listener
    }

    fun unsubscribe(listener: TelemetryListener) {
        listeners -= listener
    }

    fun publish(reading: TelemetryReading) {
        listeners.toList().forEach { it.onReading(reading) }
    }
}
