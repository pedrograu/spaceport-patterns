package spaceport.patterns.command;

import java.util.List;

public final class CommandDemo {

    public static void main(String[] args) {
        var panels = new SolarPanels();
        var bay = new CargoBay();
        var thrusters = new Thrusters();
        var console = new MissionConsole(System.out::println);

        console.run(new DeploySolarPanels(panels));
        console.run(new FireThrusters(thrusters, 10));
        console.run(new MacroCommand("Prepare for docking", List.of(
                new OpenCargoBay(bay),
                new FireThrusters(thrusters, 5))));
        report(panels, bay, thrusters);

        console.undoLast();
        report(panels, bay, thrusters);

        console.undoLast();
        report(panels, bay, thrusters);
    }

    private static void report(SolarPanels panels, CargoBay bay, Thrusters thrusters) {
        System.out.printf("Ship: panels %s, cargo bay %s, speed %d m/s%n",
                panels.isDeployed() ? "deployed" : "retracted",
                bay.isOpen() ? "open" : "closed",
                thrusters.speed());
    }
}
