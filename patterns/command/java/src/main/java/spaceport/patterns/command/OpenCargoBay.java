package spaceport.patterns.command;

public final class OpenCargoBay implements Command {

    private final CargoBay bay;
    private boolean wasOpen;

    public OpenCargoBay(CargoBay bay) {
        this.bay = bay;
    }

    @Override
    public void execute() {
        wasOpen = bay.isOpen();
        bay.open();
    }

    @Override
    public void undo() {
        if (!wasOpen) {
            bay.close();
        }
    }

    @Override
    public String description() {
        return "Open cargo bay";
    }
}
