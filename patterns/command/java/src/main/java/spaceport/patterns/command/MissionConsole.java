package spaceport.patterns.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;

public final class MissionConsole {

    private final Deque<Command> history = new ArrayDeque<>();
    private final Consumer<String> screen;

    public MissionConsole(Consumer<String> screen) {
        this.screen = screen;
    }

    public void run(Command command) {
        command.execute();
        history.push(command);
        screen.accept("Run:  " + command.description());
    }

    public void undoLast() {
        if (history.isEmpty()) {
            throw new IllegalStateException("Nothing to undo");
        }
        var command = history.pop();
        command.undo();
        screen.accept("Undo: " + command.description());
    }
}
