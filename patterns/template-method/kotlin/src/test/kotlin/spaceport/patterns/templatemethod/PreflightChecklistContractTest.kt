package spaceport.patterns.templatemethod

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class PreflightChecklistContractTest {

    @ParameterizedTest
    @MethodSource("checklists")
    fun `checks hull then fuel first`(checklist: ((String) -> Unit) -> PreflightChecklist) {
        val steps = mutableListOf<String>()
        val underTest = checklist { steps += it }

        underTest.run()

        assertThat(steps.take(2)).satisfiesExactly(
            { assertThat(it).endsWith(": hull sealed") },
            { assertThat(it).endsWith(": fuel tanks full") },
        )
    }

    @ParameterizedTest
    @MethodSource("checklists")
    fun `ends with clearance for launch`(checklist: ((String) -> Unit) -> PreflightChecklist) {
        val steps = mutableListOf<String>()
        val underTest = checklist { steps += it }

        underTest.run()

        assertThat(steps.last()).endsWith(": cleared for launch")
    }

    companion object {

        @JvmStatic
        fun checklists(): Stream<Named<((String) -> Unit) -> PreflightChecklist>> = Stream.of(
            Named.of("HaulerPreflight", ::HaulerPreflight),
            Named.of("CourierPreflight", ::CourierPreflight),
            Named.of("ProbePreflight", ::ProbePreflight),
        )
    }
}
