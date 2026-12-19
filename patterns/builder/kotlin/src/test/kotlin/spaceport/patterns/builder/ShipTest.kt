package spaceport.patterns.builder

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipTest {

    @Nested
    inner class OnSuccess {

        @Test
        fun `fills in defaults for the parts not named`() {
            val underTest = Ship(name = "Lookout")

            assertThat(underTest.engine).isEqualTo(Engine.ION)
            assertThat(underTest.cargoTonnes).isZero()
            assertThat(underTest.crew).isZero()
            assertThat(underTest.lifeSupport).isFalse()
            assertThat(underTest.comms).isEqualTo(Comms.SHORT_RANGE)
        }

        @Test
        fun `keeps every part named`() {
            val underTest = Ship(
                name = "Swift",
                engine = Engine.CHEMICAL,
                cargoTonnes = 20,
                crew = 2,
                lifeSupport = true,
                comms = Comms.DEEP_SPACE,
            )

            assertThat(underTest.name).isEqualTo("Swift")
            assertThat(underTest.engine).isEqualTo(Engine.CHEMICAL)
            assertThat(underTest.cargoTonnes).isEqualTo(20)
            assertThat(underTest.crew).isEqualTo(2)
            assertThat(underTest.lifeSupport).isTrue()
            assertThat(underTest.comms).isEqualTo(Comms.DEEP_SPACE)
        }

        @Test
        fun `accepts the arguments in any order`() {
            val underTest = Ship(lifeSupport = true, crew = 2, cargoTonnes = 20, name = "Swift")

            assertThat(underTest).isEqualTo(Ship(name = "Swift", cargoTonnes = 20, crew = 2, lifeSupport = true))
        }

        @Test
        fun `copy leaves the original ship unchanged`() {
            val underTest = aCrewedShip(crew = 2)

            underTest.copy(crew = 6)

            assertThat(underTest.crew).isEqualTo(2)
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a blank name`() {
            assertThatIllegalArgumentException()
                .isThrownBy { Ship(name = "  ") }
                .withMessage("A ship needs a name")
        }

        @Test
        fun `rejects a negative cargo capacity`() {
            assertThatIllegalArgumentException()
                .isThrownBy { Ship(name = "any-ship", cargoTonnes = -1) }
                .withMessage("Cargo capacity cannot be negative")
        }

        @Test
        fun `rejects a negative crew`() {
            assertThatIllegalArgumentException()
                .isThrownBy { Ship(name = "any-ship", crew = -1) }
                .withMessage("Crew cannot be negative")
        }

        @Test
        fun `rejects a crewed ship without life support`() {
            assertThatIllegalArgumentException()
                .isThrownBy { Ship(name = "Ore Mule", crew = 4) }
                .withMessage("A crewed ship needs life support")
        }

        @Test
        fun `rejects a copy that breaks a rule`() {
            val underTest = aCrewedShip()

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.copy(lifeSupport = false) }
                .withMessage("A crewed ship needs life support")
        }
    }
}
