package spaceport.patterns.command;

public record FireThrusters(Thrusters thrusters, int seconds) implements Command {

    public FireThrusters {
        if (seconds < 1) {
            throw new IllegalArgumentException("A burn must last at least 1 s");
        }
    }

    @Override
    public void execute() {
        thrusters.fire(seconds);
    }

    @Override
    public void undo() {
        thrusters.fireReverse(seconds);
    }

    @Override
    public String description() {
        return "Fire thrusters for " + seconds + " s";
    }
}
