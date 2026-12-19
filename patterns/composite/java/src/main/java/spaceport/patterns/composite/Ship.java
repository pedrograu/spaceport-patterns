package spaceport.patterns.composite;

import java.util.List;

public final class Ship extends Group {

    public Ship(String name, ShipModule... modules) {
        super(name, List.of(modules));
    }
}
