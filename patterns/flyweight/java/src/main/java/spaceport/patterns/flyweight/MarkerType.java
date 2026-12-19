package spaceport.patterns.flyweight;

public record MarkerType(String name, String symbol, String colour, String description) {

    public String render(int x, int y) {
        return "[" + symbol + "] " + name + " (" + colour + ") at (" + x + ", " + y + ")";
    }
}
