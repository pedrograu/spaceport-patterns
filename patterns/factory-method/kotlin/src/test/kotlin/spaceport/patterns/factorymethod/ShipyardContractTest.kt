package spaceport.patterns.factorymethod

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class ShipyardContractTest {

    @ParameterizedTest
    @MethodSource("shipyards")
    fun `assembles, tests and fuels in that order`(shipyard: ((String) -> Unit) -> Shipyard) {
        val steps = mutableListOf<String>()
        val underTest = shipyard { steps += it }

        val ship = underTest.deliver()

        assertThat(steps).satisfiesExactly(
            { assertThat(it).endsWith("assembling ${ship.name}") },
            { assertThat(it).endsWith("testing ${ship.name}, ${ship.feature}") },
            { assertThat(it).endsWith("${ship.name} fuelled and delivered") },
        )
    }

    @ParameterizedTest
    @MethodSource("shipyards")
    fun `builds a new ship for every delivery`(shipyard: ((String) -> Unit) -> Shipyard) {
        val underTest = shipyard {}

        assertThat(underTest.deliver()).isNotSameAs(underTest.deliver())
    }

    companion object {

        @JvmStatic
        fun shipyards(): Stream<Named<((String) -> Unit) -> Shipyard>> = Stream.of(
            Named.of("MarsShipyard", ::MarsShipyard),
            Named.of("EuropaShipyard", ::EuropaShipyard),
        )
    }
}
