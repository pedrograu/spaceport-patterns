package spaceport.patterns.decorator

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class AddOnContractTest {

    @ParameterizedTest
    @MethodSource("addOns")
    fun `keeps the wrapped description as a prefix`(addOn: (Cargo) -> Cargo) {
        val underTest = addOn(aCargo(description = "Ice cores"))

        assertThat(underTest.description()).startsWith("Ice cores, ")
    }

    @ParameterizedTest
    @MethodSource("addOns")
    fun `never lowers the price`(addOn: (Cargo) -> Cargo) {
        val wrapped = anyCargo()

        val underTest = addOn(wrapped)

        assertThat(underTest.price()).isGreaterThan(wrapped.price())
    }

    @ParameterizedTest
    @MethodSource("addOns")
    fun `wraps another add-on`(addOn: (Cargo) -> Cargo) {
        val underTest = addOn(CryoStorage(aCargo(description = "Ice cores")))

        assertThat(underTest.description()).startsWith("Ice cores, cryo-storage, ")
    }

    companion object {

        @JvmStatic
        fun addOns(): Stream<Named<(Cargo) -> Cargo>> = Stream.of(
            Named.of("CryoStorage", ::CryoStorage),
            Named.of("Insurance", ::Insurance),
            Named.of("PriorityHandling", ::PriorityHandling),
        )
    }
}
