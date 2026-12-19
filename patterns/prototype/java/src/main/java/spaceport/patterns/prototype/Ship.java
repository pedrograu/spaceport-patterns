package spaceport.patterns.prototype;

import java.util.ArrayList;
import java.util.List;

public final class Ship {

    private String name;
    private final int crew;
    private final List<String> modules;

    public Ship(String name, int crew, List<String> modules) {
        this.name = requireName(name);
        this.crew = crew;
        this.modules = new ArrayList<>(modules);
    }

    private Ship(Ship prototype) {
        this.name = prototype.name;
        this.crew = prototype.crew;
        this.modules = new ArrayList<>(prototype.modules);
    }

    public Ship copy() {
        return new Ship(this);
    }

    public void rename(String name) {
        this.name = requireName(name);
    }

    public void addModule(String module) {
        modules.add(module);
    }

    public String name() {
        return name;
    }

    public int crew() {
        return crew;
    }

    public List<String> modules() {
        return List.copyOf(modules);
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A ship needs a name");
        }
        return name;
    }
}
