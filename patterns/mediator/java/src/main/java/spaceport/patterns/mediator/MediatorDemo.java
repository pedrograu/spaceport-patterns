package spaceport.patterns.mediator;

import java.util.List;

public final class MediatorDemo {

    public static void main(String[] args) {
        var control = new DockingControl(
                List.of(new DockingPad("Pad 1")),
                List.of(new Tug("Tug 1")),
                System.out::println);

        var swift = new Ship("Swift", control);
        var oreMule = new Ship("Ore Mule", control);

        swift.requestDocking();
        oreMule.requestDocking();
        swift.depart();
    }
}
