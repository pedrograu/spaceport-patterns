package spaceport.patterns.composite;

import java.util.List;

public interface FleetPart {

    String name();

    int massTonnes();

    List<String> describe();

    default String summary() {
        return name() + ": " + massTonnes() + " t";
    }
}
