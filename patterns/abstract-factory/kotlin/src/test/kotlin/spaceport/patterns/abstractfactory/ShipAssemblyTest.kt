package spaceport.patterns.abstractfactory

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipAssemblyTest {

    @Nested
    inner class WithAnySupplier {

        @Test
        fun `fits the engine the supplier provides`() {
            val engine = anyEngine()
            val underTest = ShipAssembly(aSupplier(engine = engine))

            val hauler = underTest.buildHauler()

            assertThat(hauler.engine).isSameAs(engine)
        }

        @Test
        fun `fits the life support the supplier provides`() {
            val lifeSupport = anyLifeSupport()
            val underTest = ShipAssembly(aSupplier(lifeSupport = lifeSupport))

            val hauler = underTest.buildHauler()

            assertThat(hauler.lifeSupport).isSameAs(lifeSupport)
        }

        @Test
        fun `fits the comms the supplier provides`() {
            val comms = anyComms()
            val underTest = ShipAssembly(aSupplier(comms = comms))

            val hauler = underTest.buildHauler()

            assertThat(hauler.comms).isSameAs(comms)
        }
    }

    @Nested
    inner class WithASiteSupplier {

        @Test
        fun `builds a hauler fit for Mars from Mars modules`() {
            val underTest = ShipAssembly(MarsModules)

            val hauler = underTest.buildHauler()

            assertThat(sitesOf(hauler)).containsOnly(Site.MARS)
        }

        @Test
        fun `builds a hauler fit for Europa from Europa modules`() {
            val underTest = ShipAssembly(EuropaModules)

            val hauler = underTest.buildHauler()

            assertThat(sitesOf(hauler)).containsOnly(Site.EUROPA)
        }
    }
}
