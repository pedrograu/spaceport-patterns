package spaceport.patterns.observer

fun main() {
    val feed = TelemetryFeed()
    val missionLog = MissionLog(::println)

    feed.subscribe(FuelGauge(::println))
    feed.subscribe(HullTemperatureAlarm(thresholdKelvin = 1000, screen = ::println))
    feed.subscribe(missionLog)

    feed.publish(TelemetryReading("Swift", fuelPercent = 82, hullKelvin = 640))
    feed.publish(TelemetryReading("Swift", fuelPercent = 79, hullKelvin = 1180))

    println("Launch complete: the mission log unsubscribes.")
    feed.unsubscribe(missionLog)

    feed.publish(TelemetryReading("Swift", fuelPercent = 77, hullKelvin = 1210))
}
