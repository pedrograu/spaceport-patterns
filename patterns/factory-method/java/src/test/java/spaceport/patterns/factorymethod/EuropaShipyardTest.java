package spaceport.patterns.factorymethod;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EuropaShipyardTest {

    private final List<String> steps = new ArrayList<>();
    private final Shipyard underTest = new EuropaShipyard(steps::add);

    @Test
    void deliversAnIceBreaker() {
        assertThat(underTest.deliver()).isInstanceOf(IceBreaker.class);
    }

    @Test
    void testsTheShipAgainstTheIce() {
        underTest.deliver();

        assertThat(steps).contains("Europa shipyard: testing Ice Breaker, hull heated against the ice");
    }
}
