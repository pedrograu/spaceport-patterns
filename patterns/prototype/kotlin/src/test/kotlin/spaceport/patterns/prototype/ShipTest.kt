package spaceport.patterns.prototype

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ShipTest {

    @Nested
    inner class WhenCopied {

        @Test
        fun `copies the name, crew and modules`() {
            val underTest = aShip(name = "Standard courier", modules = listOf("chemical engine", "life support"))

            val copy = underTest.copy()

            assertThat(copy).usingRecursiveComparison().isEqualTo(underTest)
        }

        @Test
        fun `returns a new ship`() {
            val underTest = anyShip()

            val copy = underTest.copy()

            assertThat(copy).isNotSameAs(underTest)
        }
    }

    @Nested
    inner class WhenACopyChanges {

        @Test
        fun `leaves the prototype modules unchanged`() {
            val underTest = aShip(modules = listOf("chemical engine"))

            underTest.copy().addModule("deep-space comms")

            assertThat(underTest.modules).containsExactly("chemical engine")
        }

        @Test
        fun `leaves the prototype name unchanged`() {
            val underTest = aShip(name = "Standard courier")

            underTest.copy().name = "Swift"

            assertThat(underTest.name).isEqualTo("Standard courier")
        }
    }

    @Nested
    inner class WhenThePrototypeChanges {

        @Test
        fun `leaves earlier copies unchanged`() {
            val underTest = aShip(modules = listOf("chemical engine"))
            val copy = underTest.copy()

            underTest.addModule("deep-space comms")

            assertThat(copy.modules).containsExactly("chemical engine")
        }

        @Test
        fun `ignores changes to the list it was built from`() {
            val modules = mutableListOf("chemical engine")
            val underTest = aShip(modules = modules)

            modules += "deep-space comms"

            assertThat(underTest.modules).containsExactly("chemical engine")
        }
    }

    @Nested
    inner class WithADataClass {

        @Test
        fun `copy shares the module list`() {
            val underTest = ShallowShip("Standard courier", mutableListOf("chemical engine"))

            underTest.copy(name = "Swift").modules += "deep-space comms"

            assertThat(underTest.modules).containsExactly("chemical engine", "deep-space comms")
        }
    }

    @Nested
    inner class OnError {

        @Test
        fun `rejects a blank name`() {
            assertThatIllegalArgumentException()
                .isThrownBy { aShip(name = "  ") }
                .withMessage("A ship needs a name")
        }

        @Test
        fun `rejects renaming to a blank name`() {
            val underTest = anyShip()

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.name = "" }
                .withMessage("A ship needs a name")
        }
    }

    private data class ShallowShip(val name: String, val modules: MutableList<String>)
}
