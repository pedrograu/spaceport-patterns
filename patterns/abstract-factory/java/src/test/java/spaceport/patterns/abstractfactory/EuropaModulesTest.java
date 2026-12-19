package spaceport.patterns.abstractfactory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class EuropaModulesTest {

    private final ModuleSupplier underTest = new EuropaModules();

    @Test
    void suppliesOnlyModulesMadeForEuropa() {
        var sites = List.of(underTest.engine().site(), underTest.lifeSupport().site(), underTest.comms().site());

        assertThat(sites).containsOnly(Site.EUROPA);
    }
}
