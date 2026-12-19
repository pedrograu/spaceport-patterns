package spaceport.patterns.command;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.command.CommandFixtures.aCommand;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class MacroCommandTest {

    private final List<String> calls = new ArrayList<>();
    private final MacroCommand underTest = new MacroCommand("Prepare for docking", List.of(
            aCommand("open bay", calls),
            aCommand("fire thrusters", calls)));

    @Nested
    class WhenExecuted {

        @Test
        void executesEveryCommandInOrder() {
            underTest.execute();

            assertThat(calls).containsExactly("execute open bay", "execute fire thrusters");
        }
    }

    @Nested
    class WhenUndone {

        @Test
        void undoesEveryCommandInReverseOrder() {
            underTest.undo();

            assertThat(calls).containsExactly("undo fire thrusters", "undo open bay");
        }
    }

    @Test
    void usesItsOwnDescription() {
        assertThat(underTest.description()).isEqualTo("Prepare for docking");
    }
}
