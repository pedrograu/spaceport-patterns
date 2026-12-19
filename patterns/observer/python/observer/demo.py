from observer.telemetry_feed import TelemetryFeed
from observer.telemetry_listener import FuelGauge, HullTemperatureAlarm, MissionLog
from observer.telemetry_reading import TelemetryReading


def main() -> None:
    feed = TelemetryFeed()
    mission_log = MissionLog(print)

    feed.subscribe(FuelGauge(print))
    feed.subscribe(HullTemperatureAlarm(threshold_kelvin=1000, screen=print))
    feed.subscribe(mission_log)

    feed.publish(TelemetryReading("Swift", fuel_percent=82, hull_kelvin=640))
    feed.publish(TelemetryReading("Swift", fuel_percent=79, hull_kelvin=1180))

    print("Launch complete: the mission log unsubscribes.")
    feed.unsubscribe(mission_log)

    feed.publish(TelemetryReading("Swift", fuel_percent=77, hull_kelvin=1210))


if __name__ == "__main__":
    main()
