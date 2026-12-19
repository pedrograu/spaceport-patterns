package spaceport.patterns.abstractfactory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class MarsModulesTest {

    private final ModuleSupplier underTest = new MarsModules();

    @Test
    void suppliesOnlyModulesMadeForMars() {
        var sites = List.of(underTest.engine().site(), underTest.lifeSupport().site(), underTest.comms().site());

        assertThat(sites).containsOnly(Site.MARS);
    }
}
