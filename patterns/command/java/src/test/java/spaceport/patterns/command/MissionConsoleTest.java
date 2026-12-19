package spaceport.patterns.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static spaceport.patterns.command.CommandFixtures.aCommand;
import static spaceport.patterns.command.CommandFixtures.anyCommand;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class MissionConsoleTest {

    private final List<String> screen = new ArrayList<>();
    private final List<String> calls = new ArrayList<>();
    private final MissionConsole underTest = new MissionConsole(screen::add);

    @Nested
    class WhenRunning {

        @Test
        void executesTheCommand() {
            underTest.run(aCommand("open bay", calls));

            assertThat(calls).containsExactly("execute open bay");
        }

        @Test
        void showsTheCommandOnTheScreen() {
            underTest.run(aCommand("Open cargo bay", calls));

            assertThat(screen).containsExactly("Run:  Open cargo bay");
        }
    }

    @Nested
    class WhenUndoing {

        @Test
        void undoesTheLastCommand() {
            underTest.run(aCommand("open bay", calls));
            calls.clear();

            underTest.undoLast();

            assertThat(calls).containsExactly("undo open bay");
        }

        @Test
        void undoesCommandsFromNewestToOldest() {
            underTest.run(aCommand("deploy panels", calls));
            underTest.run(aCommand("open bay", calls));
            calls.clear();

            underTest.undoLast();
            underTest.undoLast();

            assertThat(calls).containsExactly("undo open bay", "undo deploy panels");
        }

        @Test
        void showsTheUndoneCommandOnTheScreen() {
            underTest.run(aCommand("Open cargo bay", calls));
            screen.clear();

            underTest.undoLast();

            assertThat(screen).containsExactly("Undo: Open cargo bay");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsAnUndoBeforeAnyCommandRan() {
            assertThatIllegalStateException()
                    .isThrownBy(underTest::undoLast)
                    .withMessage("Nothing to undo");
        }

        @Test
        void rejectsAnUndoOnceEveryCommandIsUndone() {
            underTest.run(anyCommand());
            underTest.undoLast();

            assertThatIllegalStateException()
                    .isThrownBy(underTest::undoLast)
                    .withMessage("Nothing to undo");
        }
    }
}
