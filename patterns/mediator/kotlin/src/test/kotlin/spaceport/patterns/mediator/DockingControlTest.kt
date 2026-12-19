package spaceport.patterns.mediator

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class DockingControlTest {

    private val log = mutableListOf<String>()

    @Nested
    inner class WhenAPadAndATugAreFree {

        private val pad = aPad("Pad 1")
        private val tug = aTug("Tug 1")
        private val underTest = aDockingControl(pads = listOf(pad), tugs = listOf(tug), log = log::add)

        @Test
        fun `docks the ship at the pad with the tug`() {
            underTest.requestDocking(aShip("Swift", underTest))

            assertThat(log).containsExactly("Swift asks to dock", "Swift docks at Pad 1, guided by Tug 1")
        }

        @Test
        fun `occupies the pad`() {
            underTest.requestDocking(aShip("Swift", underTest))

            assertThat(pad.isFree).isFalse()
        }

        @Test
        fun `assigns the tug`() {
            underTest.requestDocking(aShip("Swift", underTest))

            assertThat(tug.isFree).isFalse()
        }
    }

    @Nested
    inner class WhenSomePadsAreTaken {

        @Test
        fun `docks the ship at the first free pad`() {
            val underTest = aDockingControl(
                pads = listOf(aPad("Pad 1"), aPad("Pad 2")),
                tugs = listOf(aTug("Tug 1"), aTug("Tug 2")),
                log = log::add,
            )
            underTest.requestDocking(aShip("Swift", underTest))

            underTest.requestDocking(aShip("Ore Mule", underTest))

            assertThat(log.last()).isEqualTo("Ore Mule docks at Pad 2, guided by Tug 2")
        }
    }

    @Nested
    inner class WhenNothingIsFree {

        @Test
        fun `puts the ship in line when no pad is free`() {
            val underTest = aDockingControl(pads = listOf(aPad("Pad 1")), tugs = listOf(aTug("Tug 1"), aTug("Tug 2")), log = log::add)
            underTest.requestDocking(aShip("Swift", underTest))

            underTest.requestDocking(aShip("Ore Mule", underTest))

            assertThat(log.last()).isEqualTo("Ore Mule waits in line, position 1")
        }

        @Test
        fun `puts the ship in line when no tug is free`() {
            val underTest = aDockingControl(pads = listOf(aPad("Pad 1"), aPad("Pad 2")), tugs = listOf(aTug("Tug 1")), log = log::add)
            underTest.requestDocking(aShip("Swift", underTest))

            underTest.requestDocking(aShip("Ore Mule", underTest))

            assertThat(log.last()).isEqualTo("Ore Mule waits in line, position 1")
        }

        @Test
        fun `gives each waiting ship its place in line`() {
            val underTest = aDockingControl(log = log::add)
            underTest.requestDocking(aShip("Swift", underTest))
            underTest.requestDocking(aShip("Ore Mule", underTest))

            underTest.requestDocking(aShip("Ice Breaker", underTest))

            assertThat(log.last()).isEqualTo("Ice Breaker waits in line, position 2")
        }
    }

    @Nested
    inner class WhenAShipDeparts {

        private val pad = aPad("Pad 1")
        private val tug = aTug("Tug 1")
        private val underTest = aDockingControl(pads = listOf(pad), tugs = listOf(tug), log = log::add)
        private val swift = aShip("Swift", underTest)

        @Test
        fun `frees the pad and the tug`() {
            underTest.requestDocking(swift)

            underTest.departed(swift)

            assertThat(pad.isFree).isTrue()
            assertThat(tug.isFree).isTrue()
        }

        @Test
        fun `logs the departure`() {
            underTest.requestDocking(swift)

            underTest.departed(swift)

            assertThat(log.last()).isEqualTo("Swift leaves Pad 1 with Tug 1")
        }

        @Test
        fun `docks the next ship in line`() {
            underTest.requestDocking(swift)
            underTest.requestDocking(aShip("Ore Mule", underTest))

            underTest.departed(swift)

            assertThat(log.last()).isEqualTo("Ore Mule docks at Pad 1, guided by Tug 1")
        }

        @Test
        fun `docks waiting ships in the order they asked`() {
            val oreMule = aShip("Ore Mule", underTest)
            underTest.requestDocking(swift)
            underTest.requestDocking(oreMule)
            underTest.requestDocking(aShip("Ice Breaker", underTest))

            underTest.departed(swift)
            underTest.departed(oreMule)

            assertThat(log.filter { " docks at " in it }).containsExactly(
                "Swift docks at Pad 1, guided by Tug 1",
                "Ore Mule docks at Pad 1, guided by Tug 1",
                "Ice Breaker docks at Pad 1, guided by Tug 1",
            )
        }
    }

    @Nested
    inner class OnError {

        private val underTest = aDockingControl()

        @Test
        fun `rejects a departure from a ship that is not docked`() {
            val swift = aShip("Swift", underTest)

            assertThatIllegalStateException()
                .isThrownBy { underTest.departed(swift) }
                .withMessage("Swift is not docked")
        }

        @Test
        fun `rejects a departure from a ship still in line`() {
            underTest.requestDocking(aShip("Swift", underTest))
            val oreMule = aShip("Ore Mule", underTest)
            underTest.requestDocking(oreMule)

            assertThatIllegalStateException()
                .isThrownBy { underTest.departed(oreMule) }
                .withMessage("Ore Mule is not docked")
        }

        @Test
        fun `rejects a second request from a docked ship`() {
            val swift = aShip("Swift", underTest)
            underTest.requestDocking(swift)

            assertThatIllegalStateException()
                .isThrownBy { underTest.requestDocking(swift) }
                .withMessage("Swift has already asked to dock")
        }

        @Test
        fun `rejects a second request from a ship in line`() {
            underTest.requestDocking(aShip("Swift", underTest))
            val oreMule = aShip("Ore Mule", underTest)
            underTest.requestDocking(oreMule)

            assertThatIllegalStateException()
                .isThrownBy { underTest.requestDocking(oreMule) }
                .withMessage("Ore Mule has already asked to dock")
        }

        @Test
        fun `rejects a control with no pads`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aDockingControl(pads = emptyList()) }
                .withMessage("Docking control needs at least one pad")
        }

        @Test
        fun `rejects a control with no tugs`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aDockingControl(tugs = emptyList()) }
                .withMessage("Docking control needs at least one tug")
        }
    }
}
