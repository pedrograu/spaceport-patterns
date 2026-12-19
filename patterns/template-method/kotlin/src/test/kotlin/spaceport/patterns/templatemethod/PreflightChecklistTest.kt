package spaceport.patterns.templatemethod

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PreflightChecklistTest {

    @Nested
    inner class WithACrew {

        @Test
        fun `runs every step in order`() {
            val steps = mutableListOf<String>()
            val underTest = aChecklist(ship = "Tug", cargoStep = "tow cable coiled", log = { steps += it })

            underTest.run()

            assertThat(steps).containsExactly(
                "Tug: hull sealed",
                "Tug: fuel tanks full",
                "Tug: tow cable coiled",
                "Tug: crew briefed",
                "Tug: cleared for launch",
            )
        }

        @Test
        fun `briefs the crew by default`() {
            val steps = mutableListOf<String>()
            val underTest = anyChecklist { steps += it }

            underTest.run()

            assertThat(steps).contains("any-ship: crew briefed")
        }
    }

    @Nested
    inner class WithoutACrew {

        @Test
        fun `skips the crew briefing`() {
            val steps = mutableListOf<String>()
            val underTest = aChecklist(ship = "Tug", cargoStep = "tow cable coiled", crewed = false, log = { steps += it })

            underTest.run()

            assertThat(steps).containsExactly(
                "Tug: hull sealed",
                "Tug: fuel tanks full",
                "Tug: tow cable coiled",
                "Tug: cleared for launch",
            )
        }
    }

    @Nested
    inner class OnEveryRun {

        @Test
        fun `repeats the whole checklist`() {
            val steps = mutableListOf<String>()
            val underTest = anyChecklist { steps += it }

            underTest.run()
            underTest.run()

            assertThat(steps).hasSize(10)
        }
    }
}
