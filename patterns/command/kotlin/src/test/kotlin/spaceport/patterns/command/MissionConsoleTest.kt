package spaceport.patterns.command

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class MissionConsoleTest {

    private val screen = mutableListOf<String>()
    private val calls = mutableListOf<String>()
    private val underTest = MissionConsole { screen += it }

    @Nested
    inner class WhenRunning {

        @Test
        fun `executes the command`() {
            underTest.run(aCommand("open bay", calls))

            assertThat(calls).containsExactly("execute open bay")
        }

        @Test
        fun `shows the command on the screen`() {
            underTest.run(aCommand("Open cargo bay", calls))

            assertThat(screen).containsExactly("Run:  Open cargo bay")
        }
    }

    @Nested
    inner class WhenUndoing {

        @Test
        fun `undoes the last command`() {
            underTest.run(aCommand("open bay", calls))
            calls.clear()

            underTest.undoLast()

            assertThat(calls).containsExactly("undo open bay")
        }

        @Test
        fun `undoes commands from newest to oldest`() {
            underTest.run(aCommand("deploy panels", calls))
            underTest.run(aCommand("open bay", calls))
            calls.clear()

            underTest.undoLast()
            underTest.undoLast()

            assertThat(calls).containsExactly("undo open bay", "undo deploy panels")
        }

        @Test
        fun `shows the undone command on the screen`() {
            underTest.run(aCommand("Open cargo bay", calls))
            screen.clear()

            underTest.undoLast()

            assertThat(screen).containsExactly("Undo: Open cargo bay")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects an undo before any command ran`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.undoLast() }
                .withMessage("Nothing to undo")
        }

        @Test
        fun `rejects an undo once every command is undone`() {
            underTest.run(anyCommand())
            underTest.undoLast()

            assertThatIllegalStateException()
                .isThrownBy { underTest.undoLast() }
                .withMessage("Nothing to undo")
        }
    }
}
