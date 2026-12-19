package spaceport.patterns.mediator

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ColleaguesTest {

    @Nested
    inner class AShip {

        private val log = mutableListOf<String>()
        private val control = aDockingControl(pads = listOf(aPad("Pad 1")), tugs = listOf(aTug("Tug 1")), log = log::add)
        private val underTest = Ship("Swift", control)

        @Test
        fun `asks docking control to dock`() {
            underTest.requestDocking()

            assertThat(log).containsExactly("Swift asks to dock", "Swift docks at Pad 1, guided by Tug 1")
        }

        @Test
        fun `tells docking control when it departs`() {
            underTest.requestDocking()

            underTest.depart()

            assertThat(log.last()).isEqualTo("Swift leaves Pad 1 with Tug 1")
        }
    }

    @Nested
    inner class ADockingPad {

        private val underTest = aPad("Pad 1")

        @Test
        fun `starts free`() {
            assertThat(underTest.isFree).isTrue()
        }

        @Test
        fun `is not free once occupied`() {
            underTest.occupy()

            assertThat(underTest.isFree).isFalse()
        }

        @Test
        fun `is free again once released`() {
            underTest.occupy()

            underTest.release()

            assertThat(underTest.isFree).isTrue()
        }

        @Test
        fun `rejects occupying an occupied pad`() {
            underTest.occupy()

            assertThatIllegalStateException()
                .isThrownBy { underTest.occupy() }
                .withMessage("Pad 1 is already occupied")
        }

        @Test
        fun `rejects releasing a free pad`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.release() }
                .withMessage("Pad 1 is not occupied")
        }
    }

    @Nested
    inner class ATug {

        private val underTest = aTug("Tug 1")

        @Test
        fun `starts free`() {
            assertThat(underTest.isFree).isTrue()
        }

        @Test
        fun `is not free once assigned`() {
            underTest.assign()

            assertThat(underTest.isFree).isFalse()
        }

        @Test
        fun `is free again once released`() {
            underTest.assign()

            underTest.release()

            assertThat(underTest.isFree).isTrue()
        }

        @Test
        fun `rejects assigning a busy tug`() {
            underTest.assign()

            assertThatIllegalStateException()
                .isThrownBy { underTest.assign() }
                .withMessage("Tug 1 is already busy")
        }

        @Test
        fun `rejects releasing a free tug`() {
            assertThatIllegalStateException()
                .isThrownBy { underTest.release() }
                .withMessage("Tug 1 is not busy")
        }
    }
}
