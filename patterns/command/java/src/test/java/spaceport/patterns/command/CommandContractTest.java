package spaceport.patterns.command;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.command.CommandFixtures.aShipWithSystemsOff;
import static spaceport.patterns.command.CommandFixtures.aShipWithSystemsOn;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import spaceport.patterns.command.CommandFixtures.ShipSystems;

class CommandContractTest {

    static Stream<Named<Function<ShipSystems, Command>>> commands() {
        return Stream.of(
                Named.of("DeploySolarPanels", ship -> new DeploySolarPanels(ship.panels())),
                Named.of("OpenCargoBay", ship -> new OpenCargoBay(ship.bay())),
                Named.of("FireThrusters", ship -> new FireThrusters(ship.thrusters(), 10)),
                Named.of("MacroCommand", ship -> new MacroCommand("Prepare for docking", List.of(
                        new OpenCargoBay(ship.bay()),
                        new FireThrusters(ship.thrusters(), 5)))));
    }

    @ParameterizedTest
    @MethodSource("commands")
    void changesTheShipWhenExecuted(Function<ShipSystems, Command> command) {
        var ship = aShipWithSystemsOff();
        var before = ship.snapshot();
        var underTest = command.apply(ship);

        underTest.execute();

        assertThat(ship.snapshot()).isNotEqualTo(before);
    }

    @ParameterizedTest
    @MethodSource("commands")
    void undoRestoresAShipWithSystemsOff(Function<ShipSystems, Command> command) {
        var ship = aShipWithSystemsOff();
        var before = ship.snapshot();
        var underTest = command.apply(ship);

        underTest.execute();
        underTest.undo();

        assertThat(ship.snapshot()).isEqualTo(before);
    }

    @ParameterizedTest
    @MethodSource("commands")
    void undoRestoresAShipWithSystemsOn(Function<ShipSystems, Command> command) {
        var ship = aShipWithSystemsOn();
        var before = ship.snapshot();
        var underTest = command.apply(ship);

        underTest.execute();
        underTest.undo();

        assertThat(ship.snapshot()).isEqualTo(before);
    }

    @ParameterizedTest
    @MethodSource("commands")
    void hasADescription(Function<ShipSystems, Command> command) {
        var underTest = command.apply(aShipWithSystemsOff());

        assertThat(underTest.description()).isNotBlank();
    }
}
