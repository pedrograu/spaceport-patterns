package spaceport.patterns.bridge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class RadioTransmitterTest {

    @Test
    void broadcastsToAllShipsInRange() {
        var channel = new ArrayList<String>();
        var underTest = new RadioTransmitter(channel::add);

        underTest.send("POSITION Swift: near Mars");

        assertThat(channel).containsExactly("[radio, all ships in range] POSITION Swift: near Mars");
    }
}
