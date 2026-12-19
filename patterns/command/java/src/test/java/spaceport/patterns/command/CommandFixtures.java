package spaceport.patterns.command;

import java.util.ArrayList;
import java.util.List;

final class CommandFixtures {

    private CommandFixtures() {
    }

    static Command anyCommand() {
        return aCommand("any-command", new ArrayList<>());
    }

    static Command aCommand(String description, List<String> calls) {
        return new Command() {
            @Override
            public void execute() {
                calls.add("execute " + description);
            }

            @Override
            public void undo() {
                calls.add("undo " + description);
            }

            @Override
            public String description() {
                return description;
            }
        };
    }

    static ShipSystems aShipWithSystemsOff() {
        return new ShipSystems(new SolarPanels(), new CargoBay(), new Thrusters());
    }

    static ShipSystems aShipWithSystemsOn() {
        var ship = aShipWithSystemsOff();
        ship.panels().deploy();
        ship.bay().open();
        ship.thrusters().fire(20);
        return ship;
    }

    record ShipSystems(SolarPanels panels, CargoBay bay, Thrusters thrusters) {

        List<Object> snapshot() {
            return List.of(panels.isDeployed(), bay.isOpen(), thrusters.speed());
        }
    }
}
