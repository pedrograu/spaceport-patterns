package spaceport.patterns.command;

public interface Command {

    void execute();

    void undo();

    String description();
}
