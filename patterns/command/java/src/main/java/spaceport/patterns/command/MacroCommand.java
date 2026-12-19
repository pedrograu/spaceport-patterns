package spaceport.patterns.command;

import java.util.List;

public record MacroCommand(String description, List<Command> commands) implements Command {

    public MacroCommand {
        commands = List.copyOf(commands);
    }

    @Override
    public void execute() {
        commands.forEach(Command::execute);
    }

    @Override
    public void undo() {
        commands.reversed().forEach(Command::undo);
    }
}
