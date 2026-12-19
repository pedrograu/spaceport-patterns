package spaceport.patterns.flyweight;

public record Marker(MarkerType type, int x, int y) {

    public String render() {
        return type.render(x, y);
    }
}
