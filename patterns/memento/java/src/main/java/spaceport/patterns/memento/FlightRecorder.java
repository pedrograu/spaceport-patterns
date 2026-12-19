package spaceport.patterns.memento;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import spaceport.patterns.memento.NavigationComputer.CourseSnapshot;

public final class FlightRecorder {

    private final Deque<CourseSnapshot> snapshots = new ArrayDeque<>();
    private final NavigationComputer computer;
    private final Consumer<String> log;

    public FlightRecorder(NavigationComputer computer, Consumer<String> log) {
        this.computer = computer;
        this.log = log;
    }

    public void save() {
        snapshots.push(computer.save());
        log.accept("Recorder: course saved");
    }

    public void restoreLast() {
        if (snapshots.isEmpty()) {
            throw new IllegalStateException("No saved course to restore");
        }
        computer.restore(snapshots.pop());
        log.accept("Recorder: course restored");
    }
}
