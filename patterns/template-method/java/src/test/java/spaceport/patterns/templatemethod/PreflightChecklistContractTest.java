package spaceport.patterns.templatemethod;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class PreflightChecklistContractTest {

    static Stream<Named<Function<Consumer<String>, PreflightChecklist>>> checklists() {
        return Stream.of(
                Named.of("HaulerPreflight", HaulerPreflight::new),
                Named.of("CourierPreflight", CourierPreflight::new),
                Named.of("ProbePreflight", ProbePreflight::new));
    }

    @ParameterizedTest
    @MethodSource("checklists")
    void checksHullThenFuelFirst(Function<Consumer<String>, PreflightChecklist> checklist) {
        var steps = new ArrayList<String>();
        var underTest = checklist.apply(steps::add);

        underTest.run();

        assertThat(steps.subList(0, 2)).satisfiesExactly(
                step -> assertThat(step).endsWith(": hull sealed"),
                step -> assertThat(step).endsWith(": fuel tanks full"));
    }

    @ParameterizedTest
    @MethodSource("checklists")
    void endsWithClearanceForLaunch(Function<Consumer<String>, PreflightChecklist> checklist) {
        var steps = new ArrayList<String>();
        var underTest = checklist.apply(steps::add);

        underTest.run();

        assertThat(steps.getLast()).endsWith(": cleared for launch");
    }
}
