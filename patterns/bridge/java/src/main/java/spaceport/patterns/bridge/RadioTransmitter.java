package spaceport.patterns.bridge;

import java.util.function.Consumer;

public final class RadioTransmitter implements Transmitter {

    private final Consumer<String> channel;

    public RadioTransmitter(Consumer<String> channel) {
        this.channel = channel;
    }

    @Override
    public void send(String text) {
        channel.accept("[radio, all ships in range] " + text);
    }
}
