package spaceport.patterns.bridge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class TransmitterContractTest {

    static Stream<Named<Function<Consumer<String>, Transmitter>>> transmitters() {
        return Stream.of(
                Named.of("RadioTransmitter", RadioTransmitter::new),
                Named.of("LaserTransmitter", channel -> new LaserTransmitter("Tycho", channel)));
    }

    @ParameterizedTest
    @MethodSource("transmitters")
    void putsOneLineOnTheChannelPerMessage(Function<Consumer<String>, Transmitter> transmitter) {
        List<String> channel = new ArrayList<>();
        var underTest = transmitter.apply(channel::add);

        underTest.send("POSITION Swift: near Mars");
        underTest.send("MAYDAY Swift: hull breach");

        assertThat(channel).hasSize(2);
    }

    @ParameterizedTest
    @MethodSource("transmitters")
    void deliversTheTextUnchanged(Function<Consumer<String>, Transmitter> transmitter) {
        List<String> channel = new ArrayList<>();
        var underTest = transmitter.apply(channel::add);

        underTest.send("MAYDAY Swift: hull breach");

        assertThat(channel.getFirst()).endsWith("] MAYDAY Swift: hull breach");
    }
}
