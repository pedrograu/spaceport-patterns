package spaceport.patterns.state

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class ShipStateContractTest {

    private val actions = listOf<(ShipState, Ship) -> ShipState>(
        ShipState::launch,
        ShipState::reachOrbit,
        ShipState::beginLanding,
        ShipState::touchDown,
    )

    @ParameterizedTest
    @MethodSource("states")
    fun `allows exactly one action`(underTest: ShipState) {
        val allowed = actions.count { action -> runCatching { action(underTest, anyShip()) }.isSuccess }

        assertThat(allowed).isEqualTo(1)
    }

    @ParameterizedTest
    @MethodSource("states")
    fun `leads to a different state`(underTest: ShipState) {
        val next = actions.firstNotNullOf { action -> runCatching { action(underTest, anyShip()) }.getOrNull() }

        assertThat(next).isNotEqualTo(underTest)
    }

    companion object {

        @JvmStatic
        fun states(): Stream<Named<ShipState>> = Stream.of(
            Named.of("Docked", Docked),
            Named.of("Launching", Launching),
            Named.of("InOrbit", InOrbit),
            Named.of("Landing", Landing),
        )
    }
}
