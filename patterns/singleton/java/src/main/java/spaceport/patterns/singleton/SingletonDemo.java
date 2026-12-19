package spaceport.patterns.singleton;

public final class SingletonDemo {

    public static void main(String[] args) {
        var launch = new LaunchControl();
        var docking = new DockingControl();

        System.out.println("Mission clock starts at " + MissionClock.INSTANCE.reading());
        launch.burn(30);
        System.out.println("Launch control: engine burn of 30 s");
        System.out.println("Docking control reads " + docking.missionTime());
        System.out.println("Same clock instance: " + (launch.clock() == docking.clock() ? "yes" : "no"));
    }
}
