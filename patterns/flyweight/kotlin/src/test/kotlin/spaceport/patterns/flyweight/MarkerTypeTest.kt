package spaceport.patterns.flyweight

import java.lang.reflect.Modifier
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class MarkerTypeTest {

    private val underTest = anyMarkerType()

    @Test
    fun `renders its shared data at the given position`() {
        val rendered = underTest.render(12, 40)

        assertThat(rendered).isEqualTo("[!] Hazard buoy (red) at (12, 40)")
    }

    @Test
    fun `holds only final fields`() {
        val fields = MarkerType::class.java.declaredFields.map { it.modifiers }

        assertThat(fields).allMatch { Modifier.isFinal(it) }
    }
}
