package spaceport.patterns.mediator;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class DockingControl {

    private final List<DockingPad> pads;
    private final List<Tug> tugs;
    private final Consumer<String> log;
    private final Deque<Ship> waiting = new ArrayDeque<>();
    private final Map<Ship, Berth> docked = new HashMap<>();

    public DockingControl(List<DockingPad> pads, List<Tug> tugs, Consumer<String> log) {
        if (pads.isEmpty()) {
            throw new IllegalArgumentException("Docking control needs at least one pad");
        }
        if (tugs.isEmpty()) {
            throw new IllegalArgumentException("Docking control needs at least one tug");
        }
        this.pads = List.copyOf(pads);
        this.tugs = List.copyOf(tugs);
        this.log = log;
    }

    public void requestDocking(Ship ship) {
        if (docked.containsKey(ship) || waiting.contains(ship)) {
            throw new IllegalStateException(ship.name() + " has already asked to dock");
        }
        log.accept(ship.name() + " asks to dock");
        waiting.addLast(ship);
        dockWaitingShips();
        if (waiting.contains(ship)) {
            log.accept("%s waits in line, position %d".formatted(ship.name(), waiting.size()));
        }
    }

    public void departed(Ship ship) {
        var berth = docked.remove(ship);
        if (berth == null) {
            throw new IllegalStateException(ship.name() + " is not docked");
        }
        berth.pad().release();
        berth.tug().release();
        log.accept("%s leaves %s with %s".formatted(ship.name(), berth.pad().name(), berth.tug().name()));
        dockWaitingShips();
    }

    private void dockWaitingShips() {
        while (!waiting.isEmpty()) {
            var pad = pads.stream().filter(DockingPad::isFree).findFirst();
            var tug = tugs.stream().filter(Tug::isFree).findFirst();
            if (pad.isEmpty() || tug.isEmpty()) {
                return;
            }
            dock(waiting.removeFirst(), pad.get(), tug.get());
        }
    }

    private void dock(Ship ship, DockingPad pad, Tug tug) {
        pad.occupy();
        tug.assign();
        docked.put(ship, new Berth(pad, tug));
        log.accept("%s docks at %s, guided by %s".formatted(ship.name(), pad.name(), tug.name()));
    }

    private record Berth(DockingPad pad, Tug tug) {
    }
}
