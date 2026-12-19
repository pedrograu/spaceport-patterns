package spaceport.patterns.strategy

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class RouteStrategyContractTest {

    @ParameterizedTest
    @MethodSource("strategies")
    fun `chooses one of the candidates`(underTest: RouteStrategy) {
        val candidates = listOf(
            aRoute(name = "Direct burn", travelDays = 70, fuelTonnes = 900, risk = Risk.MEDIUM),
            aRoute(name = "Venus flyby", travelDays = 180, fuelTonnes = 250, risk = Risk.HIGH),
            aRoute(name = "Hohmann transfer", travelDays = 260, fuelTonnes = 400, risk = Risk.LOW),
        )

        assertThat(candidates).contains(underTest.choose(candidates))
    }

    @ParameterizedTest
    @MethodSource("strategies")
    fun `chooses the only candidate when there is one`(underTest: RouteStrategy) {
        val only = anyRoute()

        assertThat(underTest.choose(listOf(only))).isEqualTo(only)
    }

    companion object {

        @JvmStatic
        fun strategies(): Stream<Named<RouteStrategy>> = Stream.of(
            Named.of("fastest", fastest),
            Named.of("fuelEfficient", fuelEfficient),
            Named.of("safest", safest),
        )
    }
}
