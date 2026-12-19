package spaceport.patterns.mediator;

import java.util.List;
import java.util.function.Consumer;

final class DockingFixtures {

    private DockingFixtures() {
    }

    static DockingPad anyPad() {
        return aPad("any-pad");
    }

    static DockingPad aPad(String name) {
        return new DockingPad(name);
    }

    static Tug anyTug() {
        return aTug("any-tug");
    }

    static Tug aTug(String name) {
        return new Tug(name);
    }

    static Ship aShip(String name, DockingControl control) {
        return new Ship(name, control);
    }

    static DockingControlBuilder aDockingControl() {
        return new DockingControlBuilder();
    }

    static final class DockingControlBuilder {

        private List<DockingPad> pads = List.of(anyPad());
        private List<Tug> tugs = List.of(anyTug());
        private Consumer<String> log = line -> { };

        DockingControlBuilder pads(DockingPad... pads) {
            this.pads = List.of(pads);
            return this;
        }

        DockingControlBuilder tugs(Tug... tugs) {
            this.tugs = List.of(tugs);
            return this;
        }

        DockingControlBuilder log(Consumer<String> log) {
            this.log = log;
            return this;
        }

        DockingControl build() {
            return new DockingControl(pads, tugs, log);
        }
    }
}
