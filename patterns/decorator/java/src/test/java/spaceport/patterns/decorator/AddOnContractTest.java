package spaceport.patterns.decorator;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.decorator.CargoFixtures.aCargo;
import static spaceport.patterns.decorator.CargoFixtures.anyCargo;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class AddOnContractTest {

    static Stream<Named<UnaryOperator<Cargo>>> addOns() {
        return Stream.of(
                Named.of("CryoStorage", CryoStorage::new),
                Named.of("Insurance", Insurance::new),
                Named.of("PriorityHandling", PriorityHandling::new));
    }

    @ParameterizedTest
    @MethodSource("addOns")
    void keepsTheWrappedDescriptionAsAPrefix(UnaryOperator<Cargo> addOn) {
        var underTest = addOn.apply(aCargo().description("Ice cores").build());

        assertThat(underTest.description()).startsWith("Ice cores, ");
    }

    @ParameterizedTest
    @MethodSource("addOns")
    void neverLowersThePrice(UnaryOperator<Cargo> addOn) {
        var wrapped = anyCargo();

        var underTest = addOn.apply(wrapped);

        assertThat(underTest.price()).isGreaterThan(wrapped.price());
    }

    @ParameterizedTest
    @MethodSource("addOns")
    void wrapsAnotherAddOn(UnaryOperator<Cargo> addOn) {
        var underTest = addOn.apply(new CryoStorage(aCargo().description("Ice cores").build()));

        assertThat(underTest.description()).startsWith("Ice cores, cryo-storage, ");
    }
}
