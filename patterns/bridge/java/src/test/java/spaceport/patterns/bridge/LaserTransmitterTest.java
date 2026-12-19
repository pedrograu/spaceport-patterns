package spaceport.patterns.bridge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.ArrayList;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class LaserTransmitterTest {

    @Nested
    class OnSuccess {

        @Test
        void aimsTheMessageAtItsTarget() {
            var channel = new ArrayList<String>();
            var underTest = new LaserTransmitter("Tycho", channel::add);

            underTest.send("MAYDAY Swift: hull breach");

            assertThat(channel).containsExactly("[laser to Tycho] MAYDAY Swift: hull breach");
        }
    }

    @Nested
    class OnError {

        @Test
        void rejectsABlankTarget() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new LaserTransmitter(" ", text -> {
                    }))
                    .withMessage("A laser transmitter needs a target");
        }
    }
}
