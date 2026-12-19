package spaceport.patterns.command

class MissionConsole(private val screen: (String) -> Unit) {

    private val history = ArrayDeque<Command>()

    fun run(command: Command) {
        command.execute()
        history.addLast(command)
        screen("Run:  ${command.description}")
    }

    fun undoLast() {
        val command = history.removeLastOrNull() ?: error("Nothing to undo")
        command.undo()
        screen("Undo: ${command.description}")
    }
}
