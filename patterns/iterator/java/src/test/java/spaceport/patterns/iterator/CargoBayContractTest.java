package spaceport.patterns.iterator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static spaceport.patterns.iterator.CargoFixtures.aShipment;
import static spaceport.patterns.iterator.CargoFixtures.anyShipment;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class CargoBayContractTest {

    static Stream<Named<Function<List<Shipment>, Iterable<Shipment>>>> bays() {
        return Stream.of(
                Named.of("SlottedCargoBay", CargoFixtures::aSlottedCargoBayHolding),
                Named.of("PriorityCargoBay", CargoFixtures::aPriorityCargoBayHolding));
    }

    @ParameterizedTest
    @MethodSource("bays")
    void iteratesEveryStoredShipmentExactlyOnce(Function<List<Shipment>, Iterable<Shipment>> aBayHolding) {
        var shipments = List.of(
                aShipment().name("Mining drills").build(),
                aShipment().name("Water ice").build(),
                aShipment().name("Habitat panels").build());
        var underTest = aBayHolding.apply(shipments);

        assertThat(underTest).containsExactlyInAnyOrderElementsOf(shipments);
    }

    @ParameterizedTest
    @MethodSource("bays")
    void yieldsNothingWhenEmpty(Function<List<Shipment>, Iterable<Shipment>> aBayHolding) {
        var underTest = aBayHolding.apply(List.of());

        assertThat(underTest).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("bays")
    void startsAgainWithEveryNewIterator(Function<List<Shipment>, Iterable<Shipment>> aBayHolding) {
        var underTest = aBayHolding.apply(List.of(anyShipment()));
        underTest.iterator().next();

        assertThat(underTest).hasSize(1);
    }

    @ParameterizedTest
    @MethodSource("bays")
    void throwsWhenTheIteratorIsExhausted(Function<List<Shipment>, Iterable<Shipment>> aBayHolding) {
        var iterator = aBayHolding.apply(List.of(anyShipment())).iterator();
        iterator.next();

        assertThat(iterator.hasNext()).isFalse();
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(iterator::next);
    }
}
