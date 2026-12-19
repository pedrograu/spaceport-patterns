package spaceport.patterns.composite;

import java.util.List;

public final class Squadron extends Group {

    public Squadron(String name, FleetPart... parts) {
        super(name, List.of(parts));
    }
}
