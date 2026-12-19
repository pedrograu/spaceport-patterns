package spaceport.patterns.bridge;

import java.util.function.Consumer;

public final class LaserTransmitter implements Transmitter {

    private final String target;
    private final Consumer<String> channel;

    public LaserTransmitter(String target, Consumer<String> channel) {
        if (target.isBlank()) {
            throw new IllegalArgumentException("A laser transmitter needs a target");
        }
        this.target = target;
        this.channel = channel;
    }

    @Override
    public void send(String text) {
        channel.accept("[laser to " + target + "] " + text);
    }
}
