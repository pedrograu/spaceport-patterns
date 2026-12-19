package spaceport.patterns.composite

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class FleetPartContractTest {

    @ParameterizedTest
    @MethodSource("parts")
    fun `starts its description with its name and mass`(underTest: FleetPart) {
        assertThat(underTest.describe().first()).isEqualTo("${underTest.name}: ${underTest.massTonnes} t")
    }

    @ParameterizedTest
    @MethodSource("parts")
    fun `indents every line after the first`(underTest: FleetPart) {
        assertThat(underTest.describe().drop(1)).allSatisfy { assertThat(it).startsWith("  ") }
    }

    @ParameterizedTest
    @MethodSource("parts")
    fun `never weighs less than nothing`(underTest: FleetPart) {
        assertThat(underTest.massTonnes).isNotNegative()
    }

    companion object {

        @JvmStatic
        fun parts(): Stream<Named<FleetPart>> = Stream.of(
            Named.of("ShipModule", anyModule()),
            Named.of("Ship", Ship("Swift", aModule("Engine", 60), aModule("Comms", 10))),
            Named.of("empty Squadron", Squadron("Lunar Freight")),
            Named.of(
                "nested Squadron",
                Squadron("Orbital Freight", Squadron("Lunar Freight", Ship("Swift", anyModule())), anyModule()),
            ),
        )
    }
}
