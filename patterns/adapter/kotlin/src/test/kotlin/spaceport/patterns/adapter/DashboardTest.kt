package spaceport.patterns.adapter

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class DashboardTest {

    @Nested
    inner class WithSources {

        @Test
        fun `shows one line per source in order`() {
            val screen = mutableListOf<String>()
            val underTest = Dashboard(
                listOf(
                    aSource(TelemetryReading("Swift", 82, 640)),
                    aSource(TelemetryReading("Lantern", 40, 210)),
                ),
                screen::add,
            )

            underTest.refresh()

            assertThat(screen).containsExactly(
                "Swift   | fuel 82%, hull 640 K",
                "Lantern | fuel 40%, hull 210 K",
            )
        }
    }

    @Nested
    inner class WithoutSources {

        @Test
        fun `shows nothing`() {
            val screen = mutableListOf<String>()
            val underTest = Dashboard(emptyList(), screen::add)

            underTest.refresh()

            assertThat(screen).isEmpty()
        }
    }
}
