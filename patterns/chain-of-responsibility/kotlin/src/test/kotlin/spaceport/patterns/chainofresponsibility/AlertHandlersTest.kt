package spaceport.patterns.chainofresponsibility

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import spaceport.patterns.chainofresponsibility.Severity.EMERGENCY
import spaceport.patterns.chainofresponsibility.Severity.MINOR
import spaceport.patterns.chainofresponsibility.Severity.MODERATE
import spaceport.patterns.chainofresponsibility.Severity.SERIOUS

class AlertHandlersTest {

    @Nested
    inner class OnboardComputer {

        private val underTest = onboardComputer

        @Test
        fun `handles a minor alert`() {
            assertThat(underTest.handle(anAlert(severity = MINOR))?.handledBy).isEqualTo("Onboard computer")
        }

        @Test
        fun `passes on a moderate alert`() {
            assertThat(underTest.handle(anAlert(severity = MODERATE))).isNull()
        }
    }

    @Nested
    inner class Crew {

        private val underTest = crew

        @Test
        fun `handles a moderate alert`() {
            assertThat(underTest.handle(anAlert(severity = MODERATE))?.handledBy).isEqualTo("Crew")
        }

        @Test
        fun `passes on a serious alert`() {
            assertThat(underTest.handle(anAlert(severity = SERIOUS))).isNull()
        }
    }

    @Nested
    inner class MissionControl {

        private val underTest = missionControl

        @Test
        fun `handles a serious alert`() {
            assertThat(underTest.handle(anAlert(severity = SERIOUS))?.handledBy).isEqualTo("Mission control")
        }

        @Test
        fun `passes on an emergency`() {
            assertThat(underTest.handle(anAlert(severity = EMERGENCY))).isNull()
        }
    }

    @Nested
    inner class Director {

        private val underTest = director

        @Test
        fun `handles an emergency`() {
            assertThat(underTest.handle(anAlert(severity = EMERGENCY))?.handledBy).isEqualTo("Director")
        }
    }
}
