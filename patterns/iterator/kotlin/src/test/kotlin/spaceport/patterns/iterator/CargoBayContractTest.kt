package spaceport.patterns.iterator

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatExceptionOfType
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class CargoBayContractTest {

    @ParameterizedTest
    @MethodSource("bays")
    fun `iterates every stored shipment exactly once`(aBayHolding: (List<Shipment>) -> Iterable<Shipment>) {
        val shipments = listOf(
            aShipment(name = "Mining drills"),
            aShipment(name = "Water ice"),
            aShipment(name = "Habitat panels"),
        )
        val underTest = aBayHolding(shipments)

        assertThat(underTest).containsExactlyInAnyOrderElementsOf(shipments)
    }

    @ParameterizedTest
    @MethodSource("bays")
    fun `yields nothing when empty`(aBayHolding: (List<Shipment>) -> Iterable<Shipment>) {
        val underTest = aBayHolding(emptyList())

        assertThat(underTest).isEmpty()
    }

    @ParameterizedTest
    @MethodSource("bays")
    fun `starts again with every new iterator`(aBayHolding: (List<Shipment>) -> Iterable<Shipment>) {
        val underTest = aBayHolding(listOf(anyShipment()))
        underTest.iterator().next()

        assertThat(underTest).hasSize(1)
    }

    @ParameterizedTest
    @MethodSource("bays")
    fun `throws when the iterator is exhausted`(aBayHolding: (List<Shipment>) -> Iterable<Shipment>) {
        val iterator = aBayHolding(listOf(anyShipment())).iterator()
        iterator.next()

        assertThat(iterator.hasNext()).isFalse()
        assertThatExceptionOfType(NoSuchElementException::class.java).isThrownBy { iterator.next() }
    }

    companion object {

        @JvmStatic
        fun bays(): Stream<Named<(List<Shipment>) -> Iterable<Shipment>>> = Stream.of(
            Named.of("SlottedCargoBay", ::aSlottedCargoBayHolding),
            Named.of("PriorityCargoBay", ::aPriorityCargoBayHolding),
        )
    }
}
