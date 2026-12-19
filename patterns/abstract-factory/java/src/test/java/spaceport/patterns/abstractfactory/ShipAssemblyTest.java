package spaceport.patterns.abstractfactory;

import static org.assertj.core.api.Assertions.assertThat;
import static spaceport.patterns.abstractfactory.ModuleFixtures.aSupplier;
import static spaceport.patterns.abstractfactory.ModuleFixtures.anyComms;
import static spaceport.patterns.abstractfactory.ModuleFixtures.anyEngine;
import static spaceport.patterns.abstractfactory.ModuleFixtures.anyLifeSupport;
import static spaceport.patterns.abstractfactory.ModuleFixtures.sitesOf;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShipAssemblyTest {

    @Nested
    class WithAnySupplier {

        @Test
        void fitsTheEngineTheSupplierProvides() {
            var engine = anyEngine();
            var underTest = new ShipAssembly(aSupplier(engine, anyLifeSupport(), anyComms()));

            var hauler = underTest.buildHauler();

            assertThat(hauler.engine()).isSameAs(engine);
        }

        @Test
        void fitsTheLifeSupportTheSupplierProvides() {
            var lifeSupport = anyLifeSupport();
            var underTest = new ShipAssembly(aSupplier(anyEngine(), lifeSupport, anyComms()));

            var hauler = underTest.buildHauler();

            assertThat(hauler.lifeSupport()).isSameAs(lifeSupport);
        }

        @Test
        void fitsTheCommsTheSupplierProvides() {
            var comms = anyComms();
            var underTest = new ShipAssembly(aSupplier(anyEngine(), anyLifeSupport(), comms));

            var hauler = underTest.buildHauler();

            assertThat(hauler.comms()).isSameAs(comms);
        }
    }

    @Nested
    class WithASiteSupplier {

        @Test
        void buildsAHaulerFitForMarsFromMarsModules() {
            var underTest = new ShipAssembly(new MarsModules());

            var hauler = underTest.buildHauler();

            assertThat(sitesOf(hauler)).containsOnly(Site.MARS);
        }

        @Test
        void buildsAHaulerFitForEuropaFromEuropaModules() {
            var underTest = new ShipAssembly(new EuropaModules());

            var hauler = underTest.buildHauler();

            assertThat(sitesOf(hauler)).containsOnly(Site.EUROPA);
        }
    }
}
