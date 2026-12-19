package spaceport.patterns.bridge;

@FunctionalInterface
public interface Transmitter {

    void send(String text);
}
