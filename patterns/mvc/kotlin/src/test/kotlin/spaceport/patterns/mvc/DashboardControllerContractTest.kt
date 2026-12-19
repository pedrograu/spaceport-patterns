package spaceport.patterns.mvc

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class DashboardControllerContractTest {

    @ParameterizedTest
    @MethodSource("controllers")
    fun `rejects refuelling an unknown ship`(underTest: DashboardController) {
        assertThatIllegalArgumentException()
            .isThrownBy { underTest.refuel("Lookout") }
            .withMessage("Unknown ship: Lookout")
    }

    @ParameterizedTest
    @MethodSource("controllers")
    fun `rejects raising the priority of an unknown ship`(underTest: DashboardController) {
        assertThatIllegalArgumentException()
            .isThrownBy { underTest.raisePriority("Lookout") }
            .withMessage("Unknown ship: Lookout")
    }

    companion object {

        @JvmStatic
        fun controllers(): Stream<Named<DashboardController>> {
            val model = aModel(anyShip())
            return Stream.of(
                Named.of("LiveController", LiveController(model)),
                Named.of("TrainingController", TrainingController(model) { }),
            )
        }
    }
}
