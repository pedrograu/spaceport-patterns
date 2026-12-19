package spaceport.patterns.visitor

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

class CargoOperationContractTest {

    @ParameterizedTest
    @MethodSource("everyOperationWithEveryCargo")
    fun `every operation answers for every cargo`(operation: (Cargo) -> Any, underTest: Cargo) {
        assertThat(operation(underTest)).isNotNull()
    }

    companion object {

        @JvmStatic
        fun everyOperationWithEveryCargo(): Stream<Arguments> {
            val operations = listOf<Named<(Cargo) -> Any>>(
                Named.of("customsInspection", ::customsInspection),
                Named.of("insuranceQuote", ::insuranceQuote),
            )
            val cargos = listOf<Named<Cargo>>(
                Named.of("BulkCargo", anyBulkCargo()),
                Named.of("HazardousCargo", anyHazardousCargo()),
                Named.of("PerishableCargo", anyPerishableCargo()),
            )
            return operations.flatMap { operation -> cargos.map { cargo -> Arguments.of(operation, cargo) } }.stream()
        }
    }
}
