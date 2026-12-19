package spaceport.patterns.flyweight;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.flyweight.MarkerFixtures.anyMarkerType;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class MarkerTypeTest {

    private final MarkerType underTest = anyMarkerType();

    @Test
    void rendersItsSharedDataAtTheGivenPosition() {
        var rendered = underTest.render(12, 40);

        assertThat(rendered).isEqualTo("[!] Hazard buoy (red) at (12, 40)");
    }

    @Test
    void holdsOnlyFinalFields() {
        var fields = Arrays.stream(MarkerType.class.getDeclaredFields()).map(Field::getModifiers);

        assertThat(fields).allMatch(Modifier::isFinal);
    }
}
