package spaceport.patterns.mvc;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static spaceport.patterns.mvc.DashboardFixtures.aModel;
import static spaceport.patterns.mvc.DashboardFixtures.anyShip;

import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class DashboardControllerContractTest {

    static Stream<Named<DashboardController>> controllers() {
        var model = aModel(anyShip());
        return Stream.of(
                Named.of("LiveController", new LiveController(model)),
                Named.of("TrainingController", new TrainingController(model, line -> {
                })));
    }

    @ParameterizedTest
    @MethodSource("controllers")
    void rejectsRefuellingAnUnknownShip(DashboardController underTest) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> underTest.refuel("Lookout"))
                .withMessage("Unknown ship: Lookout");
    }

    @ParameterizedTest
    @MethodSource("controllers")
    void rejectsRaisingThePriorityOfAnUnknownShip(DashboardController underTest) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> underTest.raisePriority("Lookout"))
                .withMessage("Unknown ship: Lookout");
    }
}
