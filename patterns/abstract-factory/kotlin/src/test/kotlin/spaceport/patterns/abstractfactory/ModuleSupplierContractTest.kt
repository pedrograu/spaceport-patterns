package spaceport.patterns.abstractfactory

import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class ModuleSupplierContractTest {

    @ParameterizedTest
    @MethodSource("suppliers")
    fun `supplies modules that all suit the same site`(underTest: ModuleSupplier) {
        val engineSite = underTest.engine().site

        assertThat(listOf(underTest.lifeSupport().site, underTest.comms().site)).containsOnly(engineSite)
    }

    @ParameterizedTest
    @MethodSource("suppliers")
    fun `supplies new modules for every hauler`(underTest: ModuleSupplier) {
        assertThat(underTest.engine()).isNotSameAs(underTest.engine())
        assertThat(underTest.lifeSupport()).isNotSameAs(underTest.lifeSupport())
        assertThat(underTest.comms()).isNotSameAs(underTest.comms())
    }

    companion object {

        @JvmStatic
        fun suppliers(): Stream<Named<ModuleSupplier>> = Stream.of(
            Named.of("MarsModules", MarsModules),
            Named.of("EuropaModules", EuropaModules),
        )
    }
}
