package spaceport.patterns.factorymethod;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MarsShipyardTest {

    private final List<String> steps = new ArrayList<>();
    private final Shipyard underTest = new MarsShipyard(steps::add);

    @Test
    void deliversADustRunner() {
        assertThat(underTest.deliver()).isInstanceOf(DustRunner.class);
    }

    @Test
    void testsTheShipAgainstDustStorms() {
        underTest.deliver();

        assertThat(steps).contains("Mars shipyard: testing Dust Runner, sealed against dust storms");
    }
}
