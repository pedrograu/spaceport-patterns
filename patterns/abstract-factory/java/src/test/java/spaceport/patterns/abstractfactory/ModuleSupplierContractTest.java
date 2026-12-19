package spaceport.patterns.abstractfactory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ModuleSupplierContractTest {

    static Stream<Named<ModuleSupplier>> suppliers() {
        return Stream.of(
                Named.of("MarsModules", new MarsModules()),
                Named.of("EuropaModules", new EuropaModules()));
    }

    @ParameterizedTest
    @MethodSource("suppliers")
    void suppliesModulesThatAllSuitTheSameSite(ModuleSupplier underTest) {
        var engineSite = underTest.engine().site();

        assertThat(List.of(underTest.lifeSupport().site(), underTest.comms().site())).containsOnly(engineSite);
    }

    @ParameterizedTest
    @MethodSource("suppliers")
    void suppliesNewModulesForEveryHauler(ModuleSupplier underTest) {
        assertThat(underTest.engine()).isNotSameAs(underTest.engine());
        assertThat(underTest.lifeSupport()).isNotSameAs(underTest.lifeSupport());
        assertThat(underTest.comms()).isNotSameAs(underTest.comms());
    }
}
