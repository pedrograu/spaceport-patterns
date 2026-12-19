package spaceport.patterns.observer;

public final class ObserverDemo {

    public static void main(String[] args) {
        var feed = new TelemetryFeed();
        var missionLog = new MissionLog(System.out::println);

        feed.subscribe(new FuelGauge(System.out::println));
        feed.subscribe(new HullTemperatureAlarm(1000, System.out::println));
        feed.subscribe(missionLog);

        feed.publish(new TelemetryReading("Swift", 82, 640));
        feed.publish(new TelemetryReading("Swift", 79, 1180));

        System.out.println("Launch complete: the mission log unsubscribes.");
        feed.unsubscribe(missionLog);

        feed.publish(new TelemetryReading("Swift", 77, 1210));
    }
}
