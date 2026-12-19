package spaceport.patterns.abstractfactory

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class SiteSuppliersTest {

    @Nested
    inner class Mars {

        private val underTest = MarsModules

        @Test
        fun `supplies only modules made for Mars`() {
            val sites = listOf(underTest.engine().site, underTest.lifeSupport().site, underTest.comms().site)

            assertThat(sites).containsOnly(Site.MARS)
        }
    }

    @Nested
    inner class Europa {

        private val underTest = EuropaModules

        @Test
        fun `supplies only modules made for Europa`() {
            val sites = listOf(underTest.engine().site, underTest.lifeSupport().site, underTest.comms().site)

            assertThat(sites).containsOnly(Site.EUROPA)
        }
    }
}
